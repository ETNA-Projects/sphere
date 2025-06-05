package storage

import (
    "context"
    "log"
    "sphere-storage-service/config"

    "github.com/minio/minio-go/v7"
    "github.com/minio/minio-go/v7/pkg/credentials"
)

func InitMinio(cfg config.Config) *minio.Client {
    client, err := minio.New(cfg.Endpoint, &minio.Options{
        Creds: credentials.NewStaticV4(cfg.AccessKey, cfg.SecretKey, ""),
        Secure: cfg.UseSSL,
    })
    if err != nil {
        log.Fatalf("❌ Connexion MinIO échouée: %v", err)
    }

    exists, err := client.BucketExists(context.Background(), cfg.Bucket)
    if err != nil {
        log.Fatalln(err)
    }
    if !exists {
        err := client.MakeBucket(context.Background(), cfg.Bucket, minio.MakeBucketOptions{})
        if err != nil {
            log.Fatalf("❌ Création bucket échouée: %v", err)
        }
    }
    return client
}