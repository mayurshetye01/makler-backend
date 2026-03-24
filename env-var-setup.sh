#!/bin/sh
# Usage: source ./env-var-setup.sh
# This script sets environment variables needed for local development.
# Fill in your actual secrets/keys below.

export APP_USERNAME="your_app_username_here"
export APP_PASSWORD="your_app_password_here"
export JWT_SECRET="your_jwt_secret_here"
export RESEND_API_KEY="your_resend_api_key_here"
export ONOFFICE_API_KEY="your_onoffice_api_key_here"
export ONOFFICE_API_SECRET="your_onoffice_api_secret_here"

# Add any other environment variables as needed

echo "Environment variables set for this shell session."

