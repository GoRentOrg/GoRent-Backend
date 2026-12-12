#!/bin/sh
# Make a random email-code secret if none was provided
if [ -z "$OTP_HMAC_SECRET" ]; then
  OTP_HMAC_SECRET=$(head -c 48 /dev/urandom | base64 | tr -d '\n')
  export OTP_HMAC_SECRET
fi
exec java -Xmx400m -jar app.jar --server.port="${PORT:-8080}"
