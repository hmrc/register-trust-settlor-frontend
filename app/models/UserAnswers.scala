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

import play.api.Logging
import play.api.libs.functional.syntax.*
import play.api.libs.json.*
import queries.{Gettable, Settable}
import viewmodels.{SettlorBusinessViewModel, SettlorIndividualViewModel}

import scala.util.{Failure, Success, Try}

final case class UserAnswers(
  draftId: String,
  data: JsObject = Json.obj(),
  internalAuthId: String,
  isTaxable: Boolean = true,
  existingTrustUtr: Option[String] = None
) extends Logging {

  def get[A](page: Gettable[A])(using rds: Reads[A]): Option[A] =
    getAtPath(page.path)

  def getAtPath[A](path: JsPath)(using rds: Reads[A]): Option[A] =
    Reads.at(path).reads(data) match {
      case JsSuccess(value, _) => Some(value)

      case JsError(errors) =>
        val isMissingPath = errors.forall { case (_, validationErrors) =>
          validationErrors.forall(
            _.messages.contains("error.path.missing")
          )
        }
        if (!isMissingPath) {
          logger.warn(s"Tried to read path $path errors: $errors")
        }

        None
//      case JsError(errors)     =>
//        logger.info(s"Tried to read path $path errors: $errors")
//        None
    }

  def set[A](page: Settable[A], value: A)(using writes: Writes[A]): Try[UserAnswers] = {

    val updatedData: Try[JsObject] = data.setObject(page.path, Json.toJson(value)) match {
      case JsSuccess(jsValue, _) =>
        Success(jsValue)
      case JsError(errors)       =>
        logger.warn(s"Unable to set path ${page.path} due to errors")
        Failure(JsResultException(errors))
    }

    updatedData.flatMap { d =>
      val updatedAnswers = copy(data = d)
      page.cleanup(Some(value), updatedAnswers)
    }
  }

  def remove[A](query: Settable[A]): Try[UserAnswers] = {

    val updatedData = data.removeObject(query.path) match {
      case JsSuccess(jsValue, _) =>
        Success(jsValue)
      case JsError(_)            =>
        Success(data)
    }

    updatedData.flatMap { d =>
      val updatedAnswers = copy(data = d)
      query.cleanup(None, updatedAnswers)
    }
  }

  def deleteAtPath(path: JsPath): Try[UserAnswers] =
    data
      .removeObject(path)
      .map(obj => copy(data = obj))
      .fold(
        _ => Success(this),
        result => Success(result)
      )

  val settlors: LivingSettlors = {
    val living = this.get(sections.LivingSettlors).getOrElse(List.empty)
    LivingSettlors(
      living.collect { case x: SettlorIndividualViewModel => x },
      living.collect { case x: SettlorBusinessViewModel => x }
    )
  }

}

object UserAnswers {

  given reads: Reads[UserAnswers] = (
    (__ \ "_id").read[String] and
      (__ \ "data").read[JsObject] and
      (__ \ "internalId").read[String] and
      (__ \ "isTaxable").readWithDefault[Boolean](true) and
      (__ \ "existingTrustUtr").readNullable[String]
  )(UserAnswers.apply)

  given writes: OWrites[UserAnswers] = (
    (__ \ "_id").write[String] and
      (__ \ "data").write[JsObject] and
      (__ \ "internalId").write[String] and
      (__ \ "isTaxable").write[Boolean] and
      (__ \ "existingTrustUtr").writeNullable[String]
  ) { userAnswer =>
    (
      userAnswer.draftId,
      userAnswer.data,
      userAnswer.internalAuthId,
      userAnswer.isTaxable,
      userAnswer.existingTrustUtr
    )
  }

}
