/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package models

import base.SpecBase
import org.slf4j.LoggerFactory
import play.api.libs.json.{JsNull, JsObject, JsPath, Json, Reads}
import uk.gov.hmrc.play.bootstrap.tools.LogCapturing
import ch.qos.logback.classic.{Level, Logger as LogbackLogger}

class UserAnswersSpec extends SpecBase with LogCapturing {

  private def userAnswers(data: JsObject) =
    UserAnswers(draftId = "123", data = data, internalAuthId = "test-auth-id")

  private val logger = LoggerFactory.getLogger(classOf[UserAnswers]).asInstanceOf[LogbackLogger]

  private case class Person(firstName: String, lastName: String)

  private given Reads[Person] = Json.reads[Person]

  "UserAnswers" must {

    "return Some(value) when the path exists" in {
      val answers = userAnswers(Json.obj("name" -> "Joe"))

      val result = answers.getAtPath[String](JsPath \ "name")

      result mustBe Some("Joe")
    }

    "return None without logging when the path is missing" in
      withCaptureOfLoggingFrom(logger) { logs =>
        val answers = userAnswers(Json.obj())

        val result = answers.getAtPath[String](JsPath \ "name")

        result mustBe None

        logs.filter(_.getFormattedMessage.contains("Tried to read path")) mustBe empty
      }

    "return None and log a warning when JSON data is invalid" in {
      val answers = userAnswers(Json.obj("name" -> 123))

      withCaptureOfLoggingFrom(logger) { logs =>
        val result = answers.getAtPath[String](JsPath \ "name")

        result mustBe None

        logs.exists { log =>
          log.getLevel == Level.WARN &&
          log.getFormattedMessage.contains("Tried to read path")
        } mustBe true
      }
    }

    "return None and log a warning when a required field is missing inside an existing object" in {
      val answers = userAnswers(Json.obj("person" -> Json.obj("firstName" -> "Joe")))

      withCaptureOfLoggingFrom(logger) { logs =>
        val result = answers.getAtPath[Person](JsPath \ "person")

        result mustBe None

        logs.exists { log =>
          log.getLevel == Level.WARN &&
          log.getFormattedMessage.contains("Tried to read path") &&
          log.getFormattedMessage.contains("error.path.missing")
        } mustBe true
      }
    }

    "return None without logging when the path contains null" in
      withCaptureOfLoggingFrom(logger) { logs =>
        val answers = userAnswers(Json.obj("name" -> JsNull))

        val result = answers.getAtPath[String](JsPath \ "name")

        result mustBe None

        logs.filter(_.getFormattedMessage.contains("Tried to read path")) mustBe empty
      }

    "return None and log a warning when multiple required fields are missing" in {
      val answers = userAnswers(Json.obj("person" -> Json.obj()))

      withCaptureOfLoggingFrom(logger) { logs =>
        val result = answers.getAtPath[Person](JsPath \ "person")

        result mustBe None

        logs.exists { log =>
          log.getLevel == Level.WARN &&
          log.getFormattedMessage.contains("Tried to read path")
        } mustBe true
      }
    }
  }

}
