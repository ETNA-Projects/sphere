package handlers

import (
    "context"
    "net/http"
    "net/url"
    "path/filepath"
    "strconv"
    "strings"
    "time"

    "github.com/gin-gonic/gin"
    "github.com/minio/minio-go/v7"
)

func UploadHandler(client *minio.Client, bucket string) gin.HandlerFunc {
    return func(c *gin.Context) {
        file, err := c.FormFile("file")
        if err != nil {
            c.JSON(http.StatusBadRequest, gin.H{"error": "Fichier manquant"})
            return
        }

        timestamp := strconv.FormatInt(time.Now().Unix(), 10)
        ext := filepath.Ext(file.Filename)
        filename := timestamp + "_" + strings.TrimSuffix(file.Filename, ext) + ext

        openedFile, _ := file.Open()
        defer openedFile.Close()

        _, err = client.PutObject(context.Background(), bucket, filename, openedFile, file.Size, minio.PutObjectOptions{
            ContentType: file.Header.Get("Content-Type"),
        })
        if err != nil {
            c.JSON(http.StatusInternalServerError, gin.H{"error": "Upload échoué"})
            return
        }

        c.JSON(http.StatusOK, gin.H{"filename": filename, "message": "Fichier uploadé avec succès"})
    }
}

func ListHandler(client *minio.Client, bucket string) gin.HandlerFunc {
    return func(c *gin.Context) {
        var files []string
        for obj := range client.ListObjects(context.Background(), bucket, minio.ListObjectsOptions{Recursive: true}) {
            if obj.Err == nil {
                files = append(files, obj.Key)
            }
        }
        c.JSON(http.StatusOK, gin.H{"files": files})
    }
}

func DownloadHandler(client *minio.Client, bucket string) gin.HandlerFunc {
    return func(c *gin.Context) {
        filename := c.Param("filename")
        presignedURL, err := client.PresignedGetObject(context.Background(), bucket, filename, 15*time.Minute, url.Values{})
        if err != nil {
            c.JSON(http.StatusInternalServerError, gin.H{"error": "Génération du lien échouée"})
            return
        }
        c.JSON(http.StatusOK, gin.H{"url": presignedURL.String()})
    }
}