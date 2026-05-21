#!/bin/bash
# SSL certificate setup for PWT server
#
# Option A — Let's Encrypt (public domain):
#   ./setup-ssl.sh <public-domain>
#   Requires: public DNS A record pointing to this server, port 80 accessible
#
# Option B — Alibaba Cloud SSL Certificate:
#   1. Purchase or apply for a free SSL cert in Alibaba Cloud SSL Console
#   2. Download the certificate for Nginx
#   3. Upload cert files to /etc/ssl/pwt/ (or similar path)
#   4. Update nginx-pwt.conf ssl_certificate and ssl_certificate_key paths
#   5. Run: nginx -t && systemctl reload nginx
#
# Prerequisites (Option A):
#   - Ubuntu 22.04 LTS
#   - Nginx installed
#   - Domain DNS pointing to this server
#   - Port 80 accessible (for Certbot HTTP challenge)

set -euo pipefail

if [ $# -ne 1 ]; then
    echo "Usage: $0 <domain>"
    echo "Example: $0 pwt.internal.example.com"
    exit 1
fi

DOMAIN="$1"

echo "=== Installing Certbot ==="
apt-get update
apt-get install -y certbot python3-certbot-nginx

echo "=== Obtaining SSL certificate for $DOMAIN ==="
certbot --nginx -d "$DOMAIN" --non-interactive --agree-tos -m admin@qizhi.com

echo "=== Verifying auto-renewal ==="
certbot renew --dry-run

echo ""
echo "=== SSL setup complete ==="
echo "Certificate: /etc/letsencrypt/live/$DOMAIN/fullchain.pem"
echo "Private key: /etc/letsencrypt/live/$DOMAIN/privkey.pem"
echo ""
echo "Auto-renewal is configured via systemd timer."
echo "Test renewal with: certbot renew --dry-run"
