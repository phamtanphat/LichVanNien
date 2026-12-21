package app.lichvannien.core.fengshui

import kotlin.test.Test
import kotlin.test.assertEquals

class BatTrachCungPhiTest {

    @Test
    fun calculatesGoldenVietnameseBirthYearsIncludingDigitFiveSubstitution() {
        // 1986 Bính Dần: Male = 5 -> Khôn (Tây Tứ Mệnh), Female = Khảm (Đông Tứ Mệnh)
        assertEquals(CungPhi.KHON, BatTrachCungPhi.calculate(1986, ProfileGender.MALE))
        assertEquals(CungPhi.KHAM, BatTrachCungPhi.calculate(1986, ProfileGender.FEMALE))

        // 1990 Canh Ngọ: Male = Khảm, Female = 5 -> Cấn (Tây Tứ Mệnh)
        assertEquals(CungPhi.KHAM, BatTrachCungPhi.calculate(1990, ProfileGender.MALE))
        assertEquals(CungPhi.CAN_NE, BatTrachCungPhi.calculate(1990, ProfileGender.FEMALE))

        // 1994 Giáp Tuất: Male = Càn (Tây Tứ Mệnh), Female = Ly (Đông Tứ Mệnh)
        assertEquals(CungPhi.CAN_NW, BatTrachCungPhi.calculate(1994, ProfileGender.MALE))
        assertEquals(CungPhi.LY, BatTrachCungPhi.calculate(1994, ProfileGender.FEMALE))

        // 1995 Ất Hợi: Male = 5 -> Khôn, Female = Khảm
        assertEquals(CungPhi.KHON, BatTrachCungPhi.calculate(1995, ProfileGender.MALE))
        assertEquals(CungPhi.KHAM, BatTrachCungPhi.calculate(1995, ProfileGender.FEMALE))

        // 2000 Canh Thìn: Male = Ly, Female = Càn
        assertEquals(CungPhi.LY, BatTrachCungPhi.calculate(2000, ProfileGender.MALE))
        assertEquals(CungPhi.CAN_NW, BatTrachCungPhi.calculate(2000, ProfileGender.FEMALE))

        // 2001 Tân Tỵ: Male = Cấn, Female = Đoài
        assertEquals(CungPhi.CAN_NE, BatTrachCungPhi.calculate(2001, ProfileGender.MALE))
        assertEquals(CungPhi.DOAI, BatTrachCungPhi.calculate(2001, ProfileGender.FEMALE))

        // 2004 Giáp Thân: Male = 5 -> Khôn, Female = Khảm
        assertEquals(CungPhi.KHON, BatTrachCungPhi.calculate(2004, ProfileGender.MALE))
        assertEquals(CungPhi.KHAM, BatTrachCungPhi.calculate(2004, ProfileGender.FEMALE))

        // 2026 Bính Ngọ: s = 1 -> Male = Khảm, Female = 5 -> Cấn
        assertEquals(CungPhi.KHAM, BatTrachCungPhi.calculate(2026, ProfileGender.MALE))
        assertEquals(CungPhi.CAN_NE, BatTrachCungPhi.calculate(2026, ProfileGender.FEMALE))
    }
}
