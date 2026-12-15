#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

INSTALLED_KERNEL_TARGET := $(PRODUCT_OUT)/kernel

DTB_SUBFOLDER := nvidia/

INSTALLED_DTBIMAGE_TARGET := $(PRODUCT_OUT)/install/nx-plat.dtimg
$(INSTALLED_DTBIMAGE_TARGET): $(INSTALLED_KERNEL_TARGET) | mkdtimg
	echo -e ${CL_GRN}"Building nx DTImage"${CL_RST}
	@mkdir -p $(PRODUCT_OUT)/install
	$(HOST_OUT_EXECUTABLES)/mkdtimg create $@ --page_size=0x1000 \
		$(KERNEL_OUT)/arch/arm64/boot/dts/tegra210-odin.dtb    --id=0x4F44494E --rev=0xa00 \
		$(KERNEL_OUT)/arch/arm64/boot/dts/tegra210b01-odin.dtb --id=0x4F44494E --rev=0xb01 \
		$(KERNEL_OUT)/arch/arm64/boot/dts/tegra210b01-vali.dtb --id=0x56414C49 --rev=0xa00 \
		$(KERNEL_OUT)/arch/arm64/boot/dts/tegra210b01-fric.dtb --id=0x46524947 --rev=0xa00

ALL_DEFAULT_INSTALLED_MODULES += $(INSTALLED_DTBIMAGE_TARGET)

INSTALLED_RADIOIMAGE_TARGET += $(INSTALLED_DTBIMAGE_TARGET)

CEC_XML_SYMLINK := $(TARGET_OUT_VENDOR)/etc/permissions/android.hardware.hdmi.cec.xml
$(CEC_XML_SYMLINK): $(LOCAL_INSTALLED_MODULE)
	$(hide) ln -sf /data/vendor/permissions/android.hardware.hdmi.cec.xml $@

ALL_DEFAULT_INSTALLED_MODULES += $(CEC_XML_SYMLINK)
