package side.flab.goforawalk.app.support.r2

import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.S3Configuration
import java.net.URI

private val log = KotlinLogging.logger {}

@Configuration
@EnableConfigurationProperties(R2Properties::class)
class R2Config(
  private val properties: R2Properties
) {
  @Bean
  fun s3Client(): S3Client {
    val endpoint = "https://${properties.accountId}.r2.cloudflarestorage.com"

    val s3Client = S3Client.builder()
      .region(Region.of("auto"))  // R2는 "auto" 리전 사용
      .endpointOverride(URI.create(endpoint))
      .credentialsProvider(
        StaticCredentialsProvider.create(
          AwsBasicCredentials.create(
            properties.accessKeyId,
            properties.secretAccessKey
          )
        )
      )
      .serviceConfiguration(
        S3Configuration.builder()
          .pathStyleAccessEnabled(true)  // R2 필수 설정
          .build()
      )
      .build()

    log.info { "Cloudflare R2 initialized with account ID: ${properties.accountId}" }
    return s3Client
  }
}
