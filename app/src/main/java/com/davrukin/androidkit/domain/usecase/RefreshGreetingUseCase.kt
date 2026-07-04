package com.davrukin.androidkit.domain.usecase

import com.davrukin.androidkit.domain.repository.GreetingRepository
import javax.inject.Inject

class RefreshGreetingUseCase @Inject constructor(
    private val greetingRepository: GreetingRepository,
) {

    suspend operator fun invoke(): String {
        return greetingRepository.fetchGreeting()
    }
}
