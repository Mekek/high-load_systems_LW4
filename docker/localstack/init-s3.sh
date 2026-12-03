#!/bin/sh
set -eu

bucket="${S3_BUCKET:-poster-files}"

awslocal s3api head-bucket --bucket "$bucket" >/dev/null 2>&1 || \
  awslocal s3api create-bucket --bucket "$bucket"

if [ -d /legacy-files ]; then
  awslocal s3 cp /legacy-files "s3://$bucket" --recursive
fi
