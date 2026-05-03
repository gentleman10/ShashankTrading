#!/bin/bash
# DEV ENVIRONMENT
# Run using: source env-dev.sh

# The master password to decrypt the properties in application.yml
export JASYPT_ENCRYPTOR_PASSWORD="your-secure-master-password"

export UPSTOX_REDIRECT_URI="https://<your-ngrok-id>.ngrok-free.app/oauth/upstox/callback"

echo "Loaded DEV profile for Upstox (with Jasypt Password)"
