#!/bin/sh
echo "⏳ Attente que MinIO soit prêt sur minio:9000..."

until curl -s http://minio:9000/minio/health/ready; do
  >&2 echo "MinIO pas encore prêt..."
  sleep 2
done

echo "✅ MinIO est prêt, lancement de l'application..."
exec ./app
