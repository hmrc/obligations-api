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

package v3.retrieveCrystallisation

import api.models.errors.*
import api.services.{AuditStub, AuthStub, DownstreamStub, MtdIdLookupStub}
import play.api.http.HeaderNames.ACCEPT
import play.api.http.Status.*
import play.api.libs.json.{JsValue, Json}
import play.api.libs.ws.{WSRequest, WSResponse}
import play.api.test.Helpers.AUTHORIZATION
import support.IntegrationBaseSpec

class RetrieveCrystallisationObligationsControllerHipISpec extends IntegrationBaseSpec {

  "Calling the retrieve crystallisation obligations endpoint" should {

    "return a 200 status code" when {

      "any valid request is made" in new Test {

        override def setupStubs(): Unit = {
          DownstreamStub.onSuccess(DownstreamStub.GET, downstreamUri, downstreamQueryParams, OK, downstreamResponse)
        }

        val response: WSResponse = await(request().withQueryStringParameters("taxYear" -> taxYear).get())
        response.status shouldBe OK
        response.json shouldBe singleObligationResponseBody
        response.header("Content-Type") shouldBe Some("application/json")
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }

      "more than one obligation but only one has incomeSourceId ITSA" in new Test {
        override val downstreamResponse: JsValue = Json.parse(
          """
            |{
            |  "success": {
            |    "obligations": [
            |      {
            |        "identification": {
            |          "incomeSourceType": "ITSF",
            |          "referenceNumber": "AB123456A",
            |          "referenceType": "NINO"
            |        },
            |        "obligationDetails": [
            |          {
            |            "status": "F",
            |            "inboundCorrespondenceFromDate": "2018-04-06",
            |            "inboundCorrespondenceToDate": "2019-04-05",
            |            "inboundCorrespondenceDateReceived": "2020-01-25",
            |            "inboundCorrespondenceDueDate": "2020-01-31",
            |            "periodKey": "#001"
            |          }
            |        ]
            |      },
            |      {
            |        "identification": {
            |          "incomeSourceType": "ITSA",
            |          "referenceNumber": "AB123456A",
            |          "referenceType": "NINO"
            |        },
            |        "obligationDetails": [
            |          {
            |            "status": "F",
            |            "inboundCorrespondenceFromDate": "2018-04-06",
            |            "inboundCorrespondenceToDate": "2019-04-05",
            |            "inboundCorrespondenceDateReceived": "2020-01-25",
            |            "inboundCorrespondenceDueDate": "2020-01-31",
            |            "periodKey": "#002"
            |          }
            |        ]
            |      }
            |    ]
            |  }
            |}
          """.stripMargin
        )

        override def setupStubs(): Unit = {
          DownstreamStub.onSuccess(DownstreamStub.GET, downstreamUri, downstreamQueryParams, OK, downstreamResponse)
        }

        val response: WSResponse = await(request().withQueryStringParameters("taxYear" -> taxYear).get())
        response.status shouldBe OK
        response.json shouldBe singleObligationResponseBody
        response.header("Content-Type") shouldBe Some("application/json")
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }

      "more than one obligation is returned in the obligations array" in new Test {
        override val downstreamResponse: JsValue = Json.parse(
          """
            |{
            |  "success": {
            |    "obligations": [
            |      {
            |        "identification": {
            |          "incomeSourceType": "ITSA",
            |          "referenceNumber": "AB123456A",
            |          "referenceType": "NINO"
            |        },
            |        "obligationDetails": [
            |          {
            |            "status": "F",
            |            "inboundCorrespondenceFromDate": "2018-04-06",
            |            "inboundCorrespondenceToDate": "2019-04-05",
            |            "inboundCorrespondenceDateReceived": "2020-01-25",
            |            "inboundCorrespondenceDueDate": "2020-01-31",
            |            "periodKey": "#001"
            |          }
            |        ]
            |      },
            |      {
            |        "identification": {
            |          "incomeSourceType": "ITSA",
            |          "referenceNumber": "AB123456B",
            |          "referenceType": "NINO"
            |        },
            |        "obligationDetails": [
            |          {
            |            "status": "F",
            |            "inboundCorrespondenceFromDate": "2018-04-06",
            |            "inboundCorrespondenceToDate": "2019-04-05",
            |            "inboundCorrespondenceDateReceived": "2021-01-25",
            |            "inboundCorrespondenceDueDate": "2020-01-31",
            |            "periodKey": "#002"
            |          }
            |        ]
            |      }
            |    ]
            |  }
            |}
          """.stripMargin
        )

        override def setupStubs(): Unit = {
          DownstreamStub.onSuccess(DownstreamStub.GET, downstreamUri, downstreamQueryParams, OK, downstreamResponse)
        }

        val response: WSResponse = await(request().withQueryStringParameters("taxYear" -> taxYear).get())
        response.status shouldBe OK
        response.json shouldBe multipleObligationsResponseBody
        response.header("Content-Type") shouldBe Some("application/json")
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }

      "more than one obligation is returned in the obligationDetails array" in new Test {
        override val downstreamResponse: JsValue = Json.parse(
          """
            |{
            |  "success": {
            |    "obligations": [
            |      {
            |        "identification": {
            |          "incomeSourceType": "ITSA",
            |          "referenceNumber": "AB123456A",
            |          "referenceType": "NINO"
            |        },
            |        "obligationDetails": [
            |          {
            |            "status": "F",
            |            "inboundCorrespondenceFromDate": "2018-04-06",
            |            "inboundCorrespondenceToDate": "2019-04-05",
            |            "inboundCorrespondenceDateReceived": "2020-01-25",
            |            "inboundCorrespondenceDueDate": "2020-01-31",
            |            "periodKey": "#001"
            |          },
            |          {
            |            "status": "F",
            |            "inboundCorrespondenceFromDate": "2018-04-06",
            |            "inboundCorrespondenceToDate": "2019-04-05",
            |            "inboundCorrespondenceDateReceived": "2021-01-25",
            |            "inboundCorrespondenceDueDate": "2020-01-31",
            |            "periodKey": "#002"
            |          }
            |        ]
            |      }
            |    ]
            |  }
            |}
          """.stripMargin
        )

        override def setupStubs(): Unit = {
          DownstreamStub.onSuccess(DownstreamStub.GET, downstreamUri, downstreamQueryParams, OK, downstreamResponse)
        }

        val response: WSResponse = await(request().withQueryStringParameters("taxYear" -> taxYear).get())
        response.status shouldBe OK
        response.json shouldBe multipleObligationsResponseBody
        response.header("Content-Type") shouldBe Some("application/json")
        response.header("X-CorrelationId").nonEmpty shouldBe true
      }

    }

    "return error according to spec" when {

      "validation error" when {
        def validationErrorTest(requestNino: String,
                                requestTaxYear: String,
                                requestStatus: String,
                                expectedStatus: Int,
                                expectedBody: MtdError): Unit = {
          s"validation fails with ${expectedBody.code} error" in new Test {

            override val nino: String    = requestNino
            override val taxYear: String = requestTaxYear
            override val status: String  = requestStatus

            val response: WSResponse = await(request().withQueryStringParameters("taxYear" -> taxYear, "status" -> status).get())
            response.status shouldBe expectedStatus
            response.json shouldBe Json.toJson(expectedBody)
            response.header("Content-Type") shouldBe Some("application/json")
            response.header("X-CorrelationId").nonEmpty shouldBe true
          }
        }

        val input = List(
          ("AA1123A", "2017-18", "open", BAD_REQUEST, NinoFormatError),
          ("AA123456A", "20177", "open", BAD_REQUEST, TaxYearFormatError),
          ("AA123456A", "2017-18", "not-a-status", BAD_REQUEST, StatusFormatError),
          ("AA123456A", "2016-17", "open", BAD_REQUEST, RuleTaxYearNotSupportedError),
          ("AA123456A", "2017-19", "open", BAD_REQUEST, RuleTaxYearRangeInvalidError)
        )
        input.foreach(validationErrorTest.tupled)
      }

      "downstream service error" when {
        def serviceErrorTest(downstreamStatus: Int, downstreamCode: String, expectedStatus: Int, expectedBody: MtdError): Unit = {
          s"downstream returns a $downstreamCode error and status $downstreamStatus" in new Test {

            override def setupStubs(): Unit = {
              DownstreamStub.onError(DownstreamStub.GET, downstreamUri, downstreamQueryParams, downstreamStatus, errorBody(downstreamCode))
            }

            val response: WSResponse = await(request().withQueryStringParameters("taxYear" -> taxYear).get())
            response.status shouldBe expectedStatus
            response.json shouldBe Json.toJson(expectedBody)
            response.header("X-CorrelationId").nonEmpty shouldBe true
          }
        }

        val input = List(
          (BAD_REQUEST, "001", INTERNAL_SERVER_ERROR, InternalError),
          (BAD_REQUEST, "041", INTERNAL_SERVER_ERROR, InternalError),
          (FORBIDDEN, "094", BAD_REQUEST, RuleInsolventTraderError),
          (BAD_REQUEST, "002", NOT_FOUND, NotFoundError),
          (BAD_REQUEST, "025", NOT_FOUND, NotFoundError),
          (UNPROCESSABLE_ENTITY, "042", INTERNAL_SERVER_ERROR, InternalError),
          (SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", INTERNAL_SERVER_ERROR, InternalError),
          (INTERNAL_SERVER_ERROR, "SERVER_ERROR", INTERNAL_SERVER_ERROR, InternalError)
        )
        input.foreach(serviceErrorTest.tupled)

        "no obligations found" when {
          "the backend returns a 200 but nothing returned is ITSA" in new Test {

            override val downstreamResponse: JsValue = Json.parse(
              """
                |{
                |  "success": {
                |    "obligations": [
                |      {
                |        "identification": {
                |          "incomeSourceType": "ITSF",
                |          "referenceNumber": "AB123456A",
                |          "referenceType": "NINO"
                |        },
                |        "obligationDetails": [
                |          {
                |            "status": "F",
                |            "inboundCorrespondenceFromDate": "2018-04-06",
                |            "inboundCorrespondenceToDate": "2019-04-05",
                |            "inboundCorrespondenceDateReceived": "2020-01-25",
                |            "inboundCorrespondenceDueDate": "2020-01-31",
                |            "periodKey": "#001"
                |          }
                |        ]
                |      }
                |    ]
                |  }
                |}
              """.stripMargin
            )

            override def setupStubs(): Unit = {
              DownstreamStub.onSuccess(DownstreamStub.GET, downstreamUri, downstreamQueryParams, OK, downstreamResponse)
            }

            val response: WSResponse = await(request().withQueryStringParameters("taxYear" -> taxYear).get())
            response.status shouldBe NOT_FOUND
            response.json shouldBe Json.toJson(NoObligationsFoundError)
            response.header("Content-Type") shouldBe Some("application/json")
            response.header("X-CorrelationId").nonEmpty shouldBe true
          }
        }
      }
    }
  }

  private trait Test {

    val nino    = "AA123456A"
    val taxYear = "2017-18"
    val status  = "open"

    val singleObligationResponseBody: JsValue = Json.parse(
      """
        |{
        |  "obligations": [
        |    {
        |      "periodStartDate": "2018-04-06",
        |      "periodEndDate": "2019-04-05",
        |      "dueDate": "2020-01-31",
        |      "status": "fulfilled",
        |      "receivedDate": "2020-01-25"
        |    }
        |  ]
        |}
      """.stripMargin
    )

    val multipleObligationsResponseBody: JsValue = Json.parse(
      """
        |{
        |  "obligations": [
        |    {
        |      "periodStartDate": "2018-04-06",
        |      "periodEndDate": "2019-04-05",
        |      "dueDate": "2020-01-31",
        |      "status": "fulfilled",
        |      "receivedDate": "2020-01-25"
        |    },
        |    {
        |      "periodStartDate": "2018-04-06",
        |      "periodEndDate": "2019-04-05",
        |      "dueDate": "2020-01-31",
        |      "status": "fulfilled",
        |      "receivedDate": "2021-01-25"
        |    }
        |  ]
        |}
      """.stripMargin
    )

    val downstreamResponse: JsValue = Json.parse(
      """
        |{
        |  "success": {
        |    "obligations": [
        |      {
        |        "identification": {
        |          "incomeSourceType": "ITSA",
        |          "referenceNumber": "AB123456A",
        |          "referenceType": "NINO"
        |        },
        |        "obligationDetails": [
        |          {
        |            "status": "F",
        |            "inboundCorrespondenceFromDate": "2018-04-06",
        |            "inboundCorrespondenceToDate": "2019-04-05",
        |            "inboundCorrespondenceDateReceived": "2020-01-25",
        |            "inboundCorrespondenceDueDate": "2020-01-31",
        |            "periodKey": "#001"
        |          }
        |        ]
        |      }
        |    ]
        |  }
        |}
      """.stripMargin
    )

    def downstreamUri: String = s"/etmp/RESTAdapter/obligation-data/NINO/$nino/ITSA"

    def downstreamQueryParams: Map[String, String] = Map(
      "dateFrom" -> "2017-04-06",
      "dateTo"   -> "2018-04-05"
    )

    def request(): WSRequest = {
      AuditStub.audit()
      AuthStub.authorisedWithIndividualAffinityGroupAndEnrolment()
      MtdIdLookupStub.ninoFound(nino)
      setupStubs()

      buildRequest(uri)
        .withHttpHeaders(
          (ACCEPT, "application/vnd.hmrc.3.0+json"),
          (AUTHORIZATION, "Bearer 123") // some bearer token
        )
    }

    def setupStubs(): Unit = {}

    private def uri: String = s"/$nino/crystallisation"

    def errorBody(code: String): String =
      s"""
        |{
        |  "errors": {
        |    "processingDate": "2022-01-31T09:26:17Z",
        |    "code": "$code",
        |    "text": "message from HIP"
        |  }
        |}
      """.stripMargin

  }

}
