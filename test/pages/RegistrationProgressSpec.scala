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

package pages

import base.SpecBase
import models.pages.AddASettlor.NoComplete
import models.pages.IndividualOrBusiness.*
import models.pages.Status.*
import models.pages.{FullName, KindOfTrust}
import pages.deceased_settlor as deceasedPages
import pages.living_settlor.individual.SettlorAliveYesNoPage
import pages.living_settlor.{SettlorIndividualOrBusinessPage, business as businessPages, individual as individualPages}
import pages.trust_type.*

class RegistrationProgressSpec extends SpecBase {

  private val registrationProgress: RegistrationProgress = injector.instanceOf[RegistrationProgress]

  private val name: FullName       = FullName("Joe", None, "Bloggs")
  private val businessName: String = "Business Ltd."

  "Registration progress" must {

    "return None if setUpByLivingSettlorYesNoPage not answered" in {

      val result = registrationProgress.settlorsStatus(emptyUserAnswers)

      result mustBe None
    }

    "return InProgress" when {

      "setup after settlor died and deceased settlor incomplete" in {

        val userAnswers = emptyUserAnswers
          .set(SetUpByLivingSettlorYesNoPage, true)
          .success
          .value

        val result = registrationProgress.settlorsStatus(userAnswers)

        result mustBe Some(InProgress)
      }

      "setup in addition to will trust and deceased settlor incomplete" in {

        val userAnswers = emptyUserAnswers
          .set(SetUpByLivingSettlorYesNoPage, false)
          .success
          .value
          .set(KindOfTrustPage, KindOfTrust.Deed)
          .success
          .value
          .set(SetUpInAdditionToWillTrustYesNoPage, true)
          .success
          .value

        val result = registrationProgress.settlorsStatus(userAnswers)

        result mustBe Some(InProgress)
      }

      "not setup in addition to will trust and no living settlors" in {

        val userAnswers = emptyUserAnswers
          .set(SetUpByLivingSettlorYesNoPage, false)
          .success
          .value
          .set(KindOfTrustPage, KindOfTrust.Deed)
          .success
          .value
          .set(SetUpInAdditionToWillTrustYesNoPage, false)
          .success
          .value

        val result = registrationProgress.settlorsStatus(userAnswers)

        result mustBe Some(InProgress)
      }

      "there is an incomplete living settlor" in {

        val userAnswers = emptyUserAnswers
          .set(SetUpByLivingSettlorYesNoPage, false)
          .success
          .value
          .set(KindOfTrustPage, KindOfTrust.HeritageMaintenanceFund)
          .success
          .value
          .set(SettlorIndividualOrBusinessPage(0), Individual)
          .success
          .value
          .set(SettlorAliveYesNoPage(0), true)
          .success
          .value
          .set(individualPages.SettlorIndividualNamePage(0), name)
          .success
          .value
          .set(LivingSettlorStatus(0), Completed)
          .success
          .value
          .set(SettlorIndividualOrBusinessPage(1), Business)
          .success
          .value
          .set(businessPages.SettlorBusinessNamePage(1), businessName)
          .success
          .value

        val result = registrationProgress.settlorsStatus(userAnswers)

        result mustBe Some(InProgress)
      }

      "a living settlor is marked completed but aliveAtRegistration is missing" in {

        val userAnswers = emptyUserAnswers
          .set(SetUpByLivingSettlorYesNoPage, true)
          .success
          .value
          .set(KindOfTrustPage, KindOfTrust.Deed)
          .success
          .value
          .set(SetUpInAdditionToWillTrustYesNoPage, false)
          .success
          .value
          .set(SettlorIndividualOrBusinessPage(0), Individual)
          .success
          .value
          .set(individualPages.SettlorIndividualNamePage(0), name)
          .success
          .value
          .set(LivingSettlorStatus(0), Completed)
          .success
          .value
          .set(AddASettlorPage, NoComplete)
          .success
          .value

        val result = registrationProgress.settlorsStatus(userAnswers)

        result mustBe Some(InProgress)
      }
    }

    "return Completed" when {

      "setup after settlor died and deceased settlor complete" in {

        val userAnswers = emptyUserAnswers
          .set(SetUpByLivingSettlorYesNoPage, false)
          .success
          .value
          .set(deceasedPages.SettlorsNamePage, name)
          .success
          .value
          .set(DeceasedSettlorStatus, Completed)
          .success
          .value

        val result = registrationProgress.settlorsStatus(userAnswers)

        result mustBe Some(Completed)
      }

      "setup in addition to will trust and deceased settlor completed" in {

        val userAnswers = emptyUserAnswers
          .set(SetUpByLivingSettlorYesNoPage, true)
          .success
          .value
          .set(KindOfTrustPage, KindOfTrust.Deed)
          .success
          .value
          .set(SetUpInAdditionToWillTrustYesNoPage, true)
          .success
          .value
          .set(deceasedPages.SettlorsNamePage, name)
          .success
          .value
          .set(DeceasedSettlorStatus, Completed)
          .success
          .value

        val result = registrationProgress.settlorsStatus(userAnswers)

        result mustBe Some(Completed)
      }

      "not setup in addition to will trust and complete living settlors" in {

        val userAnswers = emptyUserAnswers
          .set(SetUpByLivingSettlorYesNoPage, true)
          .success
          .value
          .set(KindOfTrustPage, KindOfTrust.Deed)
          .success
          .value
          .set(SetUpInAdditionToWillTrustYesNoPage, false)
          .success
          .value
          .set(SettlorIndividualOrBusinessPage(0), Individual)
          .success
          .value
          .set(SettlorAliveYesNoPage(0), true)
          .success
          .value
          .set(individualPages.SettlorIndividualNamePage(0), name)
          .success
          .value
          .set(LivingSettlorStatus(0), Completed)
          .success
          .value
          .set(AddASettlorPage, NoComplete)
          .success
          .value

        val result = registrationProgress.settlorsStatus(userAnswers)

        result mustBe Some(Completed)
      }

      "there are no incomplete living settlors" in {

        val userAnswers = emptyUserAnswers
          .set(SetUpByLivingSettlorYesNoPage, true)
          .success
          .value
          .set(KindOfTrustPage, KindOfTrust.HeritageMaintenanceFund)
          .success
          .value
          .set(SettlorIndividualOrBusinessPage(0), Individual)
          .success
          .value
          .set(SettlorAliveYesNoPage(0), true)
          .success
          .value
          .set(individualPages.SettlorIndividualNamePage(0), name)
          .success
          .value
          .set(LivingSettlorStatus(0), Completed)
          .success
          .value
          .set(SettlorIndividualOrBusinessPage(1), Business)
          .success
          .value
          .set(businessPages.SettlorBusinessNamePage(1), businessName)
          .success
          .value
          .set(LivingSettlorStatus(1), Completed)
          .success
          .value
          .set(AddASettlorPage, NoComplete)
          .success
          .value

        val result = registrationProgress.settlorsStatus(userAnswers)

        result mustBe Some(Completed)
      }
    }
  }

}
