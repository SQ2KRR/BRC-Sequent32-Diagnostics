package pl.brc.mini

/** Własne palety, bez zasobów sieciowych. Wartości ARGB. */
enum class Motyw(val nazwa:String,val tlo:Int,val panel:Int,val akcent:Int,val stan:Int,val tekst:Int,val opis:Int,val linia:Int,val na_akcencie:Int,val jasny:Boolean){
    SPORT("BRC Sport",0xFF10151C.toInt(),0xFF202A35.toInt(),0xFFC7273C.toInt(),0xFF6CE0BE.toInt(),0xFFF5F6F8.toInt(),0xFFACB8C5.toInt(),0xFF394653.toInt(),0xFFFFFFFF.toInt(),false),
    CLASSIC("Classic",0xFFE8EDF1.toInt(),0xFFFFFFFF.toInt(),0xFFB31D2E.toInt(),0xFF176D50.toInt(),0xFF203143.toInt(),0xFF526474.toInt(),0xFFC0CAD4.toInt(),0xFFFFFFFF.toInt(),true),
    CARBON("Carbon",0xFF101410.toInt(),0xFF1C241E.toInt(),0xFF70D99A.toInt(),0xFF80E4A3.toInt(),0xFFE9F7EA.toInt(),0xFFA0B0A3.toInt(),0xFF35463D.toInt(),0xFF101410.toInt(),false),
    NIGHT("Night Blue",0xFF081423.toInt(),0xFF10243A.toInt(),0xFF58B5F7.toInt(),0xFF83CBFF.toInt(),0xFFE5F3FF.toInt(),0xFF98B2CB.toInt(),0xFF284360.toInt(),0xFF081423.toInt(),false);
    fun kanaly()=if(jasny)listOf(0xFF176D50.toInt(),0xFF155BA0.toInt(),0xFF9B5600.toInt(),0xFFA02665.toInt())else listOf(0xFF54D8A5.toInt(),0xFF63B5FF.toInt(),0xFFFFC568.toInt(),0xFFEA879B.toInt())
    companion object{fun z_kodu(kod:String?)=entries.firstOrNull{it.name==kod}?:SPORT}
}
