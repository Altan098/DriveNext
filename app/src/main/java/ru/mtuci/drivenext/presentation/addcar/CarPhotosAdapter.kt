package ru.mtuci.drivenext.presentation.addcar

import android.content.ContentResolver
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.common.PhotoDecoder
import ru.mtuci.drivenext.databinding.ItemCarPhotoAddBinding
import ru.mtuci.drivenext.databinding.ItemCarPhotoBinding
import ru.mtuci.drivenext.domain.model.UserCar
import java.io.IOException

/**
 * Сетка фотографий: сначала добавленные фото, в конце — ячейка «Добавить фото»,
 * пока не набралось UserCar.MAX_PHOTOS. Первая ячейка большая, как в макете.
 */
class CarPhotosAdapter(
    private val scope: CoroutineScope,
    private val resolver: ContentResolver,
    private val onAddClick: () -> Unit,
    private val onPhotoClick: (String) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var photos: List<String> = emptyList()

    fun submitList(newPhotos: List<String>) {
        photos = newPhotos
        notifyDataSetChanged()
    }

    class PhotoHolder(val binding: ItemCarPhotoBinding) : RecyclerView.ViewHolder(binding.root) {
        var job: Job? = null
    }

    class AddHolder(val binding: ItemCarPhotoAddBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getItemCount(): Int = minOf(photos.size + 1, UserCar.MAX_PHOTOS)

    override fun getItemViewType(position: Int): Int = if (position < photos.size) TYPE_PHOTO else TYPE_ADD

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_PHOTO) {
            PhotoHolder(ItemCarPhotoBinding.inflate(inflater, parent, false))
        } else {
            AddHolder(ItemCarPhotoAddBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val height = if (position == 0) R.dimen.car_photo_big else R.dimen.car_photo_small
        holder.itemView.layoutParams.height = holder.itemView.resources.getDimensionPixelSize(height)

        when (holder) {
            is PhotoHolder -> {
                val uri = photos[position]
                holder.binding.root.setOnClickListener { onPhotoClick(uri) }
                showPhoto(holder, uri)
            }
            is AddHolder -> {
                holder.binding.addText.text = holder.itemView.context
                    .getString(R.string.car_photos_add, photos.size, UserCar.MAX_PHOTOS)
                holder.binding.root.setOnClickListener { onAddClick() }
            }
        }
    }

    /** Читает миниатюру в фоне, чтобы экран не зависал. */
    private fun showPhoto(holder: PhotoHolder, uri: String) {
        holder.job?.cancel() // ячейку переиспользовали — старая загрузка не нужна
        holder.binding.photoImage.setImageDrawable(null)
        holder.job = scope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    PhotoDecoder.decode(resolver, Uri.parse(uri), PREVIEW_SIDE)
                } catch (e: IOException) {
                    null
                } catch (e: SecurityException) {
                    null
                }
            }
            if (bitmap != null) {
                holder.binding.photoImage.setImageBitmap(bitmap)
            } else {
                holder.binding.photoImage.setImageResource(R.drawable.ic_car)
            }
        }
    }

    private companion object {
        const val TYPE_PHOTO = 0
        const val TYPE_ADD = 1
        const val PREVIEW_SIDE = 1000
    }
}
