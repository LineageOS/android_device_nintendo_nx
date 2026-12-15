#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#


# Inherit some common LineageOS stuff.
$(call inherit-product, vendor/lineage/config/common_full_tv.mk)

# Inherit NX-specific LineageOS additions.
include device/nintendo/nx/lineage.mk

# Inherit some common AOSP stuff.
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit.mk)

# Inherit some common ATV stuff.
$(call inherit-product, device/google/atv/products/atv_base.mk)

# Inherit device configuration for nx.
$(call inherit-product, device/nintendo/nx/device.mk)

PRODUCT_NAME := lineage_nx
PRODUCT_DEVICE := nx
PRODUCT_BRAND := Nintendo
PRODUCT_MANUFACTURER := Nintendo
PRODUCT_MODEL := Switch
