#!/bin/bash
# PROD ENVIRONMENT (Live Trading)
# Run using: source env-prod.sh

# The master password to decrypt the properties in application.yml
export JASYPT_ENCRYPTOR_PASSWORD="your-secure-master-password"

export UPSTOX_REDIRECT_URI="https://<your-production-domain.com>/oauth/upstox/callback"

echo "Loaded PROD profile for Upstox (with Jasypt Password)"
