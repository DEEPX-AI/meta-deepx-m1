SUMMARY = "DeepX M1 Streaming Sample"
DESCRIPTION = "Recipe to install sample files with forced root ownership"
SECTION = "examples"
# The AI model in the bundle, YoloV5S_PPU.dxnn, is compiled for the DEEPX M1 NPU
# from the Ultralytics YOLOv5s weights, which are AGPL-3.0. The redistribution
# terms of the bundle as a whole are not declared yet, hence CLOSED; with CLOSED
# the AGPL-3.0 model does not show up in the image license manifest.
LICENSE = "CLOSED"

SRC_URI = "file://dx-stream-sample_1.0.1.tar.gz;unpack=0"

# walnascar: S = "${WORKDIR}" is no longer supported (insane.bbclass fatal).
# This recipe has no real source tree; the tarball lands in UNPACKDIR, so point
# S there (a WORKDIR subdir, allowed). Matches libonnxruntime_1.20.1.bb.
S = "${UNPACKDIR}"

# Defined installation path
SAMPLE_DEST_DIR = "/etc/dx-stream-sample"

RDEPENDS:${PN} += "bash"

do_install() {
    # 1. Create the target directory
    install -d ${D}${SAMPLE_DEST_DIR}

    # 2. Extract with flags to discard host UID/GID information
    # --no-same-owner: Don't try to preserve the UID/GID from the tarball
    # --no-same-permissions: Use default umask for permissions
    # walnascar: SRC_URI local files (unpack=0 included) land in UNPACKDIR, not WORKDIR
    tar --no-same-owner --no-same-permissions -xf ${UNPACKDIR}/dx-stream-sample_1.0.1.tar.gz -C ${D}${SAMPLE_DEST_DIR} --strip-components=1

    # 3. Explicitly force root ownership just to be safe (Pseudo/Fakeroot handles this)
    chown -R root:root ${D}${SAMPLE_DEST_DIR}

    # 4. Set execution permissions for the script
    if [ -f ${D}${SAMPLE_DEST_DIR}/run.sh ]; then
        chmod +x ${D}${SAMPLE_DEST_DIR}/run.sh
    fi
}

FILES:${PN} = " \
    ${SAMPLE_DEST_DIR} \
    ${SAMPLE_DEST_DIR}/* \
"

INSANE_SKIP:${PN} += "installed-vs-shipped file-rdeps"