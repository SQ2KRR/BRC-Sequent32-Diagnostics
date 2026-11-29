package pl.brc.mini

/** Warstwa prezentacji: pełna treść techniczna pozostaje w raporcie. */
object Komunikaty {
    fun stan(s:String):String=when{
        s=="Łączenie Bluetooth…" -> "Łączenie…"
        s.startsWith("Bluetooth połączony") || s.startsWith("1/5") -> "Łączenie ze sterownikiem…"
        s.startsWith("2/5") -> "Rozpoznawanie sterownika…"
        s.startsWith("Rozpoznano ") || s.startsWith("3/5") || s.startsWith("4/5") || s.startsWith("5/5") -> "Oczekiwanie na dane"
        s=="Połączono z ECU" || s.startsWith("Odczyt ECU") || s=="Wartość poza zakresem modelu" -> "Połączono z ECU"
        s=="Brak aktualnej próbki F300" -> "Oczekiwanie na dane"
        s.startsWith("Rozłączono") -> "Rozłączono"
        s in listOf("Sterownik nieobsługiwany","Utracono połączenie","Nie udało się połączyć") -> s
        s.startsWith("Wybierz") -> "Wybierz adapter Bluetooth"
        s.startsWith("Włącz Bluetooth") || s.startsWith("Najpierw sparuj") || s=="Brak uprawnienia Bluetooth" -> s
        else -> "Oczekiwanie na dane"
    }
    fun koniec(s:String,byly_pomiary:Boolean):String=when{
        s.contains("Brak dokładnego profilu") || s.contains("Brak zgodnego planu") || s.contains("Niezgodny typ protokołu") -> "Sterownik nieobsługiwany"
        byly_pomiary -> "Utracono połączenie"
        else -> "Nie udało się połączyć"
    }
    fun paliwo(s:String):String=when{
        s.startsWith("ACK FDCE") -> ""
        s.startsWith("Nie wysłano:") -> "Nie wysłano polecenia"
        else -> "Nie potwierdzono zmiany paliwa"
    }
}
