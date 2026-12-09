#!/system/bin/sh
ui_print "- Z Flip3 DeX Port (prep)"
ui_print "- Target: X-ROM One UI 8 / Android 16"
MODEL="$(getprop ro.product.model)"
ui_print "- Model: $MODEL"
# TODO after inspection: feature-flag overlay / donor priv-app placement validation.
