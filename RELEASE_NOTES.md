# RELEASE_NOTES


Release notes of the `meta-deepx-m1` layer (`scarthgap` branch). They cover the recipes; for the changes inside each component, see the release notes of its own repository (`dx_rt`, `dx_rt_npu_linux_driver`, `dx_stream`, `dx_yolo26`).

## 2026-12-17

**Component set**: dx-driver 2.7.1, dx-rt 3.5.1, dx-stream 3.2.1, dx-yolo26 0.2.1, libonnxruntime 1.20.1

Previous component set (2026-12-09): dx-yolo26 0.2.0.

### 1. Changed
- **dx-yolo26 0.2.1 is the only dx-yolo26 recipe**: It replaces the 0.2.0 recipe. The default image of `yolo26n_depth_async` is `sample_road.jpg` (was `sample_parking.jpg`). The `LICENSE` field is unchanged.
- **`README.md` and `docs/quick_guide.md`**: Component set and the default image of `yolo26n_depth_async` follow dx-yolo26 0.2.1.
- **dx-stream-sample no longer depends on `bash`**: `run.sh` in the sample bundle only contains a `gst-launch-1.0` command line, so the recipe rewrites its `#!/bin/bash` shebang to `#!/bin/sh` at install time and drops `RDEPENDS:${PN} += "bash"`. A recipe comment states that the model in the bundle is compiled from Ultralytics YOLOv5s weights (AGPL-3.0); `LICENSE` is unchanged.
- **`README.md`, license manifest path**: The path is given as `tmp/deploy/licenses/<MACHINE_ARCH>/<IMAGE_NAME>/license.manifest`, which is where scarthgap writes it (was `tmp/deploy/licenses/<image>/license.manifest`).
- **`README.md`, `INCOMPATIBLE_LICENSE`**: A note explains that the setting alone is not enough: the image must first be adjusted so that it contains no GPL-3.0 / LGPL-3.0 packages. `core-image-weston`, for example, contains `bash`, `readline`, `dosfstools` and `gnupg`.

### 2. Verification
- `core-image-weston` built for `MACHINE = "raspberrypi5"` with dx-yolo26 0.2.1; the image license manifest lists it at 0.2.1.
- `bitbake dx-stream-sample` for `MACHINE = "raspberrypi5"`: the installed `run.sh` starts with `#!/bin/sh` and the only runtime dependency of the package is `/bin/sh`.
- Not verified for this release: a build with `INCOMPATIBLE_LICENSE` set, and on-target operation.

## 2026-12-09

**Component set**: dx-driver 2.7.1, dx-rt 3.5.1, dx-stream 3.2.1, dx-yolo26 0.2.0, libonnxruntime 1.20.1

Previous component set (2026-11-05): dx-driver 2.7.0, dx-rt 3.5.0, dx-stream 3.2.0.

### 1. Changed
- **dx-driver 2.7.1 is the only driver recipe**: The recipes for 1.8.0, 2.1.0, 2.4.1, 2.6.0 and 2.7.0 are removed. A `PREFERRED_VERSION_dx-driver` that names one of them no longer resolves; remove the setting or set it to `2.7.1`.
- **dx-driver license**: `LICENSE` is `GPL-2.0-only` (was `Proprietary`). The checksum covers the `COPYING` and `LICENSE` files of the driver repository, which is GPL-2.0-only from v2.7.1 on. Devices that ship the kernel modules must offer the driver source.
- **dx-stream 3.2.1 is the only dx-stream recipe**: The recipes for 2.1.0, 2.2.0, 3.0.1, 3.1.1, 3.1.2 and 3.2.0 are removed. They declared `LICENSE = "Proprietary"` although they contain third-party tracker code (OC-SORT, lap); 3.2.1 declares it. A `PREFERRED_VERSION_dx-stream` that names one of them no longer resolves; remove the setting or set it to `3.2.1`.
- **dx-rt 3.5.1 is the only dx-rt recipe**: The recipes for 3.1.0, 3.2.0, 3.2.0-1, 3.3.2, 3.4.1 and 3.5.0 are removed, together with the patches and `setup.py` files only they used. A `PREFERRED_VERSION_dx-rt` that names one of them no longer resolves; remove the setting or set it to `3.5.1`.
- **dx-stream-sample 1.0.1 is the only dx-stream-sample recipe**: The 1.0.0 recipe and its sample bundle (`dx-stream-sample.tar.gz`, about 80 MB) are removed.
- **dx-driver `DX_PCIE`**: Only `deepx` (the default) is valid. The driver removed the Xilinx XDMA module in v2.7.1.
- **`LICENSE` fields**: Each recipe now declares the third-party code it contains, so the image license manifest (`tmp/deploy/licenses/`) is accurate.
   - dx-rt: `Proprietary & MIT & BSD-3-Clause`
   - dx-stream: `Proprietary & MIT & BSD-2-Clause & MPL-2.0`
   - dx-yolo26: `Proprietary & MIT`
   - libonnxruntime: checksum on the `LICENSE` and `ThirdPartyNotices.txt` of the prebuilt archive
- **License files on the target**: dx-rt, dx-stream, dx-yolo26 and libonnxruntime install their license and notice files under `/usr/share/licenses/<package>/`.
- **dx-rt service on `smarc-rzg3e`**: `dxrtd` is started by the systemd unit `dxrt.service`, enabled at boot. Other machines keep the SysVinit script `dxrt-init`.
- **`README.md`**: Rewritten with a quickstart, a license table and recommended `local.conf` settings for device makers (`archiver`, `create-spdx`, `COPY_LIC_MANIFEST`, `COPY_LIC_DIRS`).

### 2. Fixed
- **dx-rt**: `dxtop` failed with "Error opening terminal" from non-login shells (weston-terminal, `su`) on `smarc-rzg3e`. It is now installed with a wrapper that points it at the system terminfo database.
- **dx-rt**: Build-host paths are removed from the package when the build directory is not under `/home` (for example `/data/...`).
- **dx-rt**: On `smarc-rzg3e`, `dxrt.service` is packaged in `dx-rt`, so it is present and enabled in images that install only `dx-rt`.

### 3. Added
- **dx-rt 3.5.1** recipe. Requires dx-driver 2.7.0 or later. `NOTICE.md` gained an XNNPACK (BSD-3-Clause) entry; the `LICENSE` field is unchanged. The upstream build also installs `LICENSE` and `NOTICE.md` under `/usr/share/doc/dxrt`, packaged in `dx-rt-doc`.
- **dx-driver 2.7.1** recipe.
- **dx-stream 3.2.1** recipe. `THIRD_PARTY_NOTICES` (OC-SORT, lap, Eigen) is part of the license checksum and is installed on the target.

### 4. Verification
- `core-image-weston` built for `MACHINE = "raspberrypi5"` with this component set; the image license manifest matches the `LICENSE` field of every recipe above.
- Not verified for this release: on-target operation.

### 5. Known Limitations
- `dx-stream-sample` and `dx-yolo26-sample` are still `LICENSE = "CLOSED"`. The redistribution terms of the bundled models, videos and images are not declared by this layer; confirm them with DEEPX before putting these packages in a product image.
