/*
 * SPDX-FileCopyrightText: Cosmic-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cosmic.updater.data

/** Somebody who builds Cosmic-OS for this device. */
data class Maintainer(val name: String, val github: String) {
    val url get() = "https://github.com/$github"
}
