package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.YemeniCard
import com.example.ui.components.YemeniIdCardLayout
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val mockCard = YemeniCard(
        nationalNumber = "10190104825",
        fullName = "بلقيس حميد الدين الكبراني",
        motherName = "سلمى أحمد الشرفي",
        gender = "أنثى",
        bloodType = "O+",
        dateOfBirth = "1991-03-22",
        placeOfBirth = "مارب",
        maritalStatus = "متزوج",
        profession = "باحثة في الآثار والمخطوطات",
        issueDate = "2024-05-10",
        expiryDate = "2034-05-10",
        issuePlace = "أمانة العاصمة - صنعاء",
        cardSerial = "Y8291430",
        address = "مأرب - حي الروضة السكني",
        avatarPresetIndex = 4,
        isFavorite = true
    )

    composeTestRule.setContent { 
        MyApplicationTheme { 
            YemeniIdCardLayout(
                card = mockCard,
                isFlipped = false,
                onCardClick = {}
            ) 
        } 
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
