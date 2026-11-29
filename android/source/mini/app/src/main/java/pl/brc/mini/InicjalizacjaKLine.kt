package pl.brc.mini

/** Powtórzenie wyłącznie otwarcia sesji po całkowitej ciszy RX.
 * Pierwsza próba zachowuje czasy wersji 0.6.0. Druga ma nowy SPP.
 * Nie ponawiamy po odpowiedzi ujemnej, częściowej ani po zapisie. */
object InicjalizacjaKLine{
    const val PIERWSZA_STABILIZACJA_MS=500L
    const val PRZERWA_SPP_MS=1200L
    const val DRUGA_STABILIZACJA_MS=1000L
    const val LIMIT_RX_MS=2000L
    fun ponow(proba:Int,zadanie:ByteArray,liczba_rx:Int,anulowano:Boolean)=
        proba==1&&!anulowano&&liczba_rx==0&&zadanie.contentEquals(ProtokolMini.start())
}
