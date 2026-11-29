package pl.brc.mini
object PolitykaWznowienia{
    const val LIMIT=2
    const val PRZERWA_MS=1500L
    fun ponow(proby:Int,byly_pomiary:Boolean,wznowienie:Boolean,blad:String)=
        proby<LIMIT&&(byly_pomiary||wznowienie)&&
        !blad.contains("NRC")&&!blad.contains("Niezgodn",true)&&
        !blad.contains("Brak dokładnego profilu")&&!blad.contains("Brak zgodnego planu")
}
