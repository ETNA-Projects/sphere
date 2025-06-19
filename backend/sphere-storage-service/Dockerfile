# Dockerfile
FROM golang:1.24

WORKDIR /app

COPY go.mod go.sum ./
RUN go mod download

COPY . .

RUN go build -o app ./cmd/server

EXPOSE 8081

COPY entrypoint.sh .
CMD ["./entrypoint.sh"]
