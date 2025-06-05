package main

import (
    "log"
    "sphere-storage-service/config"
    "sphere-storage-service/internal/handlers"
    "sphere-storage-service/internal/storage"

    "github.com/gin-gonic/gin"
)

func main() {
    cfg := config.Load()
    minioClient := storage.InitMinio(cfg)

    router := gin.Default()

    router.POST("/upload", handlers.UploadHandler(minioClient, cfg.Bucket))
    router.GET("/files", handlers.ListHandler(minioClient, cfg.Bucket))
    router.GET("/download/:filename", handlers.DownloadHandler(minioClient, cfg.Bucket))

    log.Println("✅ Serveur démarré sur :8080")
    router.Run(":8080")
}