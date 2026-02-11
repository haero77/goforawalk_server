package side.flab.goforawalk.app.support.r2

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("r2")
data class R2Properties(
  val accountId: String,
  val bucketName: String,
  val accessKeyId: String,
  val secretAccessKey: String,
  val publicDomain: String
)
