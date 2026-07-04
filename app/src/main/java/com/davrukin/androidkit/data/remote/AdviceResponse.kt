package com.davrukin.androidkit.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class AdviceResponse(val slip: Slip) {

    @Serializable
    data class Slip(val advice: String)
}
