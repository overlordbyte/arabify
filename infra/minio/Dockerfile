# MinIO endi tayyor Docker image chiqarmaydi, shuning uchun uni ochiq manba kodidan yig'amiz.
# Versiya qat'iy belgilangan, shu bilan har safar bir xil natija chiqadi.
FROM golang:1.24 AS build
RUN CGO_ENABLED=0 go install github.com/minio/minio@v0.0.0-20260212201848-7aac2a2c5b7c

FROM debian:bookworm-slim
COPY --from=build /etc/ssl/certs/ca-certificates.crt /etc/ssl/certs/ca-certificates.crt
COPY --from=build /go/bin/minio /usr/local/bin/minio
RUN mkdir /data && chown 1001:1001 /data
USER 1001
EXPOSE 9000 9001
ENTRYPOINT ["minio"]
