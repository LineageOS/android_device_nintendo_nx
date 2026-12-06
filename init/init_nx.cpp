/*
   Copyright (c) 2013, The Linux Foundation. All rights reserved.
   Redistribution and use in source and binary forms, with or without
   modification, are permitted provided that the following conditions are
   met:
    * Redistributions of source code must retain the above copyright
      notice, this list of conditions and the following disclaimer.
    * Redistributions in binary form must reproduce the above
      copyright notice, this list of conditions and the following
      disclaimer in the documentation and/or other materials provided
      with the distribution.
    * Neither the name of The Linux Foundation nor the names of its
      contributors may be used to endorse or promote products derived
      from this software without specific prior written permission.
   THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED
   WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF
   MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NON-INFRINGEMENT
   ARE DISCLAIMED.  IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS
   BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
   CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
   SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR
   BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
   WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE
   OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN
   IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

#include "init_tegra.h"

#include <sys/system_properties.h>

#include <map>

//	  id      dpi
static const std::map<std::string, uint16_t> panel_dpi = {
	{ "f20",  186 }, // INN 6.2
	{ "f30",  186 }, // AUO 6.2
	{ "10",   186 }, // JDI 6.2
	{ "1020", 192 }, // INN 5.5
	{ "1030", 192 }, // AUO 5.5
	{ "1040", 192 }, // SHP 5.5
	{ "10e1", 288 }, // RR Super5 OLED FHD
	{ "2050", 186 }, // SAM 7.0
	{ "f83",  186 }, // Clone 6.2
	{ "b3",   192 }, // Clone 5.5
	{ "0",    192 }, // Clone 5.5
};

void vendor_load_properties()
{

    //   device     name      hardware   model            id      sku api dpi
	std::vector<tegra_init::devices> devices = {
        { "nx",     "odin",   "nx",      "Switch",        0x494E, 0,  27, 186 },
        { "nx",     "modin",  "nx",      "Switch v2",     0x494E, 1,  27, 186 },
        { "nx",     "vali",   "nx",      "Switch Lite",   0x4C49, 2,  27, 192 },
        { "nx",     "fric",   "nx",      "Switch OLED",   0x4947, 3,  27, 186 }
    };

	char panel_id[PROP_VALUE_MAX] = "";
	__system_property_get("ro.boot.panel_id", panel_id);

	if (auto search = panel_dpi.find(panel_id); search != panel_dpi.end())
		for (auto &device : devices)
			device.dpi = search->second;

	tegra_init ti(devices);

	tegra_init::build_version tav = { "11", "RQ1A.210105.003", "7825230_4387.0822" };
	ti.set_fingerprints(tav);

	ti.set_properties();

	if (ti.recovery_context()) {
		ti.property_set("ro.product.vendor.model", ti.property_get("ro.product.model"));
		ti.property_set("ro.product.vendor.manufacturer", ti.property_get("ro.product.manufacturer"));
	}
}
