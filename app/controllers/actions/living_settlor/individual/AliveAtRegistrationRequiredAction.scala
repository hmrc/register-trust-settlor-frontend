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

package controllers.actions.living_settlor.individual

import models.requests.RegistrationDataRequest
import pages.living_settlor.individual.SettlorAliveYesNoPage
import play.api.mvc.Results.Redirect
import play.api.mvc.{ActionFilter, Result}

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class AliveAtRegistrationRequiredAction(index: Int, draftId: String)(using ec: ExecutionContext)
    extends ActionFilter[RegistrationDataRequest] {

  override protected def executionContext: ExecutionContext = ec

  override protected def filter[A](request: RegistrationDataRequest[A]): Future[Option[Result]] =
    Future.successful(
      request.userAnswers.get(SettlorAliveYesNoPage(index)) match {
        case None    =>
          Some(
            Redirect(
              controllers.living_settlor.individual.routes.SettlorAliveYesNoController.onPageLoad(index, draftId)
            )
          )
        case Some(_) => None
      }
    )

}

class AliveAtRegistrationRequiredActionProvider @Inject() ()(using ec: ExecutionContext) {
  def apply(index: Int, draftId: String) = new AliveAtRegistrationRequiredAction(index, draftId)
}
