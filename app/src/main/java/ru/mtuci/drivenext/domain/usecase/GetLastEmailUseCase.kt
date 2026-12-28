package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.repository.AuthRepository

class GetLastEmailUseCase(private val authRepository: AuthRepository) {
    operator fun invoke(): String? = authRepository.getLastEmail()
}
