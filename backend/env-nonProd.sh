#!/bin/bash
# NON-PROD ENVIRONMENT (Staging / UAT)
# Run using: source env-nonProd.sh

# The master password to decrypt the properties in application.yml
export JASYPT_ENCRYPTOR_PASSWORD="your-secure-master-password"

export UPSTOX_REDIRECT_URI="https://scrimmage-singing-candy.ngrok-free.dev/oauth/upstox/callback"

echo "Loaded NON-PROD profile for Upstox (with Jasypt Password)"
