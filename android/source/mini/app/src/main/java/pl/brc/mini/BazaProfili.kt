package pl.brc.mini
import android.content.Context
import org.json.JSONObject
class BazaProfili(kontekst:Context){
    private val dane=kontekst.assets.open("profile_odczyt.json").bufferedReader().use{JSONObject(it.readText())}
    init{require(dane.getInt("wersja")==1)}
    private val indeks=dane.getJSONArray("firmware")
    val liczba=indeks.length()
    val z_profilem=(0 until liczba).count{!indeks.getJSONArray(it).isNull(3)}
    fun dobierz(id:Tozsamosc):ProfilOdczytu?{
        val pasujace=(0 until liczba).map{indeks.getJSONArray(it)}.filter{it.getString(0)==id.firmware&&it.getString(1)==id.sprzet}
        val r=pasujace.singleOrNull()?:return null
        if(r.isNull(3))return ProfilOdczytu(id,r.getString(2),null,0,0,emptyList())
        val sha=r.getString(3);val p=dane.getJSONObject("profile").getJSONArray(sha)
        val a=p.getJSONArray(2)
        val lista=(0 until a.length()).map{i->
            val v=a.getJSONArray(i)
            DefinicjaProfilu(Pole(v.getInt(0),v.getString(1),v.getInt(2),v.getInt(3),v.getBoolean(4),v.getString(5),v.getDouble(6),v.getDouble(7),v.getBoolean(8)),v.getString(9))
        }
        return ProfilOdczytu(id,r.getString(2),sha,p.getInt(0),p.getInt(1),lista)
    }
}
