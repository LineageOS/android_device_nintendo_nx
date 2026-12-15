#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

TARGET_TEGRA_POWER ?= lineage

# Boot Animation
TARGET_SCREEN_HEIGHT      := 1920
TARGET_SCREEN_WIDTH       := 1080

# Camera
PRODUCT_NO_CAMERA := true

# Unified device support
$(call soong_config_set,libinit,vendor_init_lib,//device/nintendo/nx:libinit_nx)

PRODUCT_VENDOR_PROPERTY_BLACKLIST := \
    ro.product.vendor.device \
    ro.product.vendor.model \
    ro.product.vendor.name \
    ro.vendor.build.fingerprint

PRODUCT_PACKAGES += \
    init_tegra
