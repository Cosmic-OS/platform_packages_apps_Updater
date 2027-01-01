/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(ExperimentalSerializationApi::class)

package com.cosmic.updater.data.source.network

import com.cosmic.updater.data.Maintainer
import com.cosmic.updater.data.Update
import com.cosmic.updater.misc.Constants
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

/** The file of a device in platform_vendor_ota. Its README says what everything means. */
@Suppress("PROVIDED_RUNTIME_TOO_LOW")
@Serializable
@JsonIgnoreUnknownKeys
data class NetworkDevice(
    @SerialName("maintainers") val maintainers: List<NetworkMaintainer> = emptyList(),
    @SerialName("builds") val builds: List<NetworkUpdate> = emptyList(),
)

@Suppress("PROVIDED_RUNTIME_TOO_LOW")
@Serializable
@JsonIgnoreUnknownKeys
data class NetworkMaintainer(
    @SerialName("name") val name: String,
    @SerialName("github") val github: String,
) {
    fun toMaintainer() = Maintainer(name, github)
}

@Suppress("PROVIDED_RUNTIME_TOO_LOW")
@Serializable
@JsonIgnoreUnknownKeys
data class NetworkUpdate(
    @SerialName("datetime") val datetime: Long,
    @SerialName("version") val version: String,
    @SerialName("filename") val filename: String,
    @SerialName("size") val size: Long,
    @SerialName("sha256") val sha256: String,
    @SerialName("url") val url: String,
    @SerialName("os_patch_level") val osPatchLevel: String? = null,
    @SerialName("os_sdk_level") val osSdkLevel: Int? = null,
    @SerialName("ota_property_files") val otaPropertyFiles: String? = null,
    @SerialName("changes") val changes: List<String> = emptyList(),
)

private data class PackageFileRange(
    val offset: Long,
    val size: Long,
)

private fun String.parsePackageFileRanges() =
    split(",").associate { token ->
        val parts = token.trim().split(":")
        parts[0].trim() to PackageFileRange(
            offset = parts[1].trim().toLong(),
            size = parts[2].trim().toLong(),
        )
    }

fun NetworkUpdate.toUpdate(): Update {
    val packageFileRanges = otaPropertyFiles?.parsePackageFileRanges().orEmpty()
    val payloadMetadataRange = packageFileRanges[Constants.AB_PAYLOAD_METADATA_PATH]
    val payloadRange = packageFileRanges[Constants.AB_PAYLOAD_BIN_PATH]
    val payloadPropertiesRange = packageFileRanges[Constants.AB_PAYLOAD_PROPERTIES_PATH]

    return Update(
        downloadId = sha256,
        name = filename,
        timestamp = datetime,
        fileSize = size,
        downloadUrl = url,
        version = version,
        osPatchLevel = osPatchLevel,
        osSdkLevel = osSdkLevel ?: 0,
        payloadMetadataOffset = payloadMetadataRange?.offset,
        payloadMetadataSize = payloadMetadataRange?.size,
        payloadOffset = payloadRange?.offset,
        payloadSize = payloadRange?.size,
        payloadPropertiesOffset = payloadPropertiesRange?.offset,
        payloadPropertiesSize = payloadPropertiesRange?.size,
        isAvailableOnline = true,
        changes = changes,
    )
}
