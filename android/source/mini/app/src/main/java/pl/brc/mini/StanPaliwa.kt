package pl.brc.mini

/** MOB10-01/02, S741-04: klasyfikacja statusu i kontrolek to osobne informacje. */
enum class Paliwo { BENZYNA, GAZ, PRZELACZANIE, NIEUSTALONE }
data class Kontrolki(val maska:Int,val miganie:Int){
    val poziom get()=maska and 15
    val rezerwa get()=poziom==1 && (miganie and 1)!=0
    val gaz get()=(maska and 16)!=0
    val benzyna get()=(maska and 32)!=0
    fun led(i:Int)=i in 0..3 && (maska and (1 shl i))!=0
    fun miga(i:Int)=led(i) && (miganie and (1 shl i))!=0
}
object StanPaliwa{
    fun status(v:Long?):Paliwo=when(v?:-1L){
        in 0L..11L,in 208L..215L->Paliwo.BENZYNA
        in 12L..18L,in 70L..198L->Paliwo.GAZ
        in 20L..69L->Paliwo.PRZELACZANIE
        else->Paliwo.NIEUSTALONE
    }
    fun zadanie(v:Long?):Boolean?=v?.takeIf{it in -128L..127L}?.let{(it and 1L)!=0L}
    fun kontrolki(a:Punkt?,b:Punkt?):Kontrolki?{
        // Oba pola muszą należeć do tej samej odebranej próbki.
        if(a==null||b==null||a.ms!=b.ms||a.ecu!=b.ecu||a.raw !in 0L..255L||b.raw !in 0L..255L)return null
        return Kontrolki(a.raw.toInt(),b.raw.toInt())
    }
}
