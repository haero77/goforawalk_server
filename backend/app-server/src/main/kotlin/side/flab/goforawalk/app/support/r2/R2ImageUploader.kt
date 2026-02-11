package side.flab.goforawalk.app.support.r2

import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import side.flab.goforawalk.app.support.image.ImageUploader
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.S3Exception

private val log = KotlinLogging.logger {}

@Component
class R2ImageUploader(
  private val r2Properties: R2Properties,
  private val s3Client: S3Client
) : ImageUploader {
  /**
   * 업로드된 이미지를 Cloudflare R2에 저장하고, 이미지 URL을 반환한다.
   * 같은 이름의 파일이 이미 존재하는 경우 덮어쓴다.
   */
  override fun uploadImage(file: MultipartFile, fileName: String): String {
    if (file.isEmpty) {
      throw IllegalArgumentException("File is empty $file")
    }

    val originalFilename = file.originalFilename ?: "untitled"
    val fileExtension = originalFilename.substringAfterLast('.', "")
    val fileNameToBeUploaded = "${fileName}${if (fileExtension.isNotEmpty()) ".$fileExtension" else ""}"

    try {
      val putObjectRequest = PutObjectRequest.builder()
        .bucket(r2Properties.bucketName)
        .key(fileNameToBeUploaded)
        .contentType(file.contentType)
        .contentLength(file.size)
        .build()

      s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.bytes))

      val imageUrl = generatePublicUrl(fileNameToBeUploaded)
      log.info { "Successfully uploaded image '${originalFilename}' to R2. URL: $imageUrl" }
      return imageUrl
    } catch (e: S3Exception) {
      log.error(e) { "Failed to upload image to R2: ${e.awsErrorDetails().errorMessage()}" }
      throw RuntimeException("Image upload failed", e)
    }
  }

  private fun generatePublicUrl(fileName: String): String {
    return "${r2Properties.publicDomain}/$fileName"
  }
}
