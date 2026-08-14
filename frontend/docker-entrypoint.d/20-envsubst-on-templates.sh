#!/bin/sh
set -eu

template_dir="${NGINX_ENVSUBST_TEMPLATE_DIR:-/etc/nginx/templates}"
output_dir="${NGINX_ENVSUBST_OUTPUT_DIR:-/etc/nginx/conf.d}"
for template in "$template_dir"/*.template; do
    [ -f "$template" ] || continue
    filename="$(basename "$template")"
    filename="${filename%.template}"
    envsubst '${BACKEND_UPSTREAM}' < "$template" > "$output_dir/$filename"
done
