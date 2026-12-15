#!/bin/bash
#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

export DEVICE="nx";
export VENDOR="nintendo"

exec ${BASH_SOURCE%/*}/../../nvidia/tegra-common/extract/extract-files.sh "$@"
