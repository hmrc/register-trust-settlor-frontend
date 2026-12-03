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

package utils

import controllers.living_settlor.business.routes as businessRoutes
import controllers.living_settlor.individual.routes as individualRoutes
import controllers.routes
import models.UserAnswers
import models.pages.Status.*
import play.api.i18n.Messages
import sections.LivingSettlors
import viewmodels.*

class AddASettlorViewHelper(userAnswers: UserAnswers, draftId: String)(using messages: Messages) {

  def rows: AddToRows = AddToRows(
    inProgress = livingSettlors._2.flatMap(parseSettlor),
    complete = livingSettlors._1.flatMap(parseSettlor)
  )

  private val livingSettlors: (List[(SettlorViewModel, Int)], List[(SettlorViewModel, Int)]) =
    userAnswers
      .get(LivingSettlors)
      .toList
      .flatten
      .zipWithIndex
      .partition(_._1.status == Completed)

  private def parseSettlor(settlor: (SettlorViewModel, Int)): Option[AddRow] = {
    val vm    = settlor._1
    val index = settlor._2

    parseToRow(vm, index)
  }

  private val defaultName = messages("entities.no.name.added")

  private def parseToRow(vm: SettlorViewModel, index: Int): Option[AddRow] =
    vm match {

      case SettlorIndividualViewModel(_, name, alive, status) =>
        Some(
          AddRow(
            name = name.getOrElse(defaultName),
            typeLabel = messages("entity.settlor.individual"),
            changeUrl = (status, alive) match {
              case (InProgress, None) =>
                individualRoutes.SettlorAliveYesNoController.onPageLoad(index, draftId).url
              case (InProgress, _)    =>
                individualRoutes.SettlorIndividualNameController.onPageLoad(index, draftId).url
              case _                  =>
                individualRoutes.SettlorIndividualAnswerController.onPageLoad(index, draftId).url
            },
            removeUrl = routes.RemoveSettlorYesNoController.onPageLoad(index, draftId).url
          )
        )

      case SettlorBusinessViewModel(_, name, status) =>
        Some(
          AddRow(
            name = name.getOrElse(defaultName),
            typeLabel = messages("entity.settlor.business"),
            changeUrl = if (status == InProgress) {
              businessRoutes.SettlorBusinessNameController.onPageLoad(index, draftId).url
            } else {
              businessRoutes.SettlorBusinessAnswerController.onPageLoad(index, draftId).url
            },
            removeUrl = routes.RemoveSettlorYesNoController.onPageLoad(index, draftId).url
          )
        )

      case _ =>
        None
    }

}
