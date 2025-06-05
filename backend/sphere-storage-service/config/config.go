package config

import (
    "log"
    "os"

    "github.com/joho/godotenv"
)

type Config struct {
    Endpoint string
    AccessKey string
    SecretKey string
    UseSSL bool
    Bucket string
}

func Load() Config {
    if err := godotenv.Load(); err != nil {
        log.Fatal("Erreur de chargement .env")
    }

    return Config{
        Endpoint: os.Getenv("MINIO_ENDPOINT"),
        AccessKey: os.Getenv("MINIO_ACCESS_KEY"),
        SecretKey: os.Getenv("MINIO_SECRET_KEY"),
        UseSSL: os.Getenv("MINIO_USE_SSL") == "true",
        Bucket: os.Getenv("MINIO_BUCKET_NAME"),
    }
}