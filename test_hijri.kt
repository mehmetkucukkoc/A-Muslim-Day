import java.util.Calendar

fun main() {
    val calendar = Calendar.getInstance()
    // Test today
    val gYear = calendar.get(Calendar.YEAR)
    val gMonth = calendar.get(Calendar.MONTH) + 1
    val gDay = calendar.get(Calendar.DAY_OF_MONTH)
    println("Gregorian: $gYear-$gMonth-$gDay")
    
    var a = (14 - gMonth) / 12
    var y = gYear + 4800 - a
    var m = gMonth + 12 * a - 3
    val jdn = gDay + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    val l = jdn - 1948440 + 10632
    val n = (l - 1) / 10631
    val l1 = l - 10631 * n + 354
    val j = ((10985 - l1) / 5316) * ((50 * l1) / 17719) + (l1 / 5670) * ((43 * l1) / 15238)
    val l2 = l1 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
    val hMonth = (24 * l2) / 709
    val hDay = l2 - (709 * hMonth) / 24
    val hYear = 30 * n + j - 30
    
    println("Hijri Raw: $hYear-$hMonth-$hDay")
}
