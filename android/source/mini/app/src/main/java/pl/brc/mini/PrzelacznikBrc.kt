package pl.brc.mini
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** Jedno pole dotykowe, rzeczywiste maski LED; brak danych nie oznacza pustego zbiornika. */
class PrzelacznikBrc(kontekst:Context):View(kontekst){
    private val pedzel=Paint(Paint.ANTI_ALIAS_FLAG)
    private var stan=Paliwo.NIEUSTALONE
    private var kontrolki:Kontrolki?=null
    private var faza=true
    fun ustaw(s:Paliwo,k:Kontrolki?,f:Boolean){
        if(stan==s&&kontrolki==k&&faza==f)return
        stan=s;kontrolki=k;faza=f;invalidate()
    }
    override fun performClick():Boolean=super.performClick()
    override fun onDraw(c:Canvas){
        super.onDraw(c)
        val skala=minOf(width,height)/120f
        if(skala<=0)return
        c.save();c.translate(width/2f,height/2f);c.scale(skala,skala)
        fun kolo(x:Float,y:Float,r:Float,kolor:Int){pedzel.style=Paint.Style.FILL;pedzel.color=kolor;c.drawCircle(x,y,r,pedzel)}
        fun obrys(r:Float,kolor:Int,s:Float){pedzel.style=Paint.Style.STROKE;pedzel.strokeWidth=s;pedzel.color=kolor;c.drawCircle(0f,0f,r,pedzel);pedzel.style=Paint.Style.FILL}
        fun napis(s:String,y:Float,rozmiar:Float){pedzel.color=Color.WHITE;pedzel.textSize=rozmiar;pedzel.textAlign=Paint.Align.CENTER;pedzel.typeface=Typeface.DEFAULT_BOLD;c.drawText(s,0f,y,pedzel)}
        val szary=0xFF454B50.toInt();val zielony=0xFF51E36D.toInt();val amber=0xFFFFAC35.toInt()
        kolo(0f,0f,58f,0xFF090C0F.toInt());kolo(0f,0f,54f,0xFF22282D.toInt())
        obrys(49f,0xFFB7BDC1.toInt(),1.4f);obrys(23f,0xFFE1E4E6.toInt(),1.5f)
        napis("BRC",2f,16f);napis("GAS EQUIPMENT",11f,4.8f)
        val k=kontrolki
        val gaz=k?.gaz?: (stan==Paliwo.GAZ)
        val pb=k?.benzyna?: (stan==Paliwo.BENZYNA)
        val przelacz=k==null&&stan==Paliwo.PRZELACZANIE
        val miga=k?.let{if(gaz&&pb)(it.miganie and 48)==48 else if(gaz)(it.miganie and 16)!=0 else if(pb)(it.miganie and 32)!=0 else false}?:przelacz
        val kolor=when{przelacz||gaz&&pb->amber;gaz->zielony;pb->amber;else->szary}
        kolo(0f,-37f,6f,if(miga&&!faza)szary else kolor)
        for(i in 0..3){
            val kat=Math.toRadians(146.0-i*37)
            val x=(cos(kat)*37).toFloat();val y=(sin(kat)*37).toFloat()
            val wl=k?.led(i)==true&&(!(k.miga(i))||faza)
            kolo(x,y,5.5f,if(wl){if(i==0&&k?.rezerwa==true)amber else zielony}else szary)
            if(k==null){pedzel.color=0xFF9AA3AA.toInt();pedzel.style=Paint.Style.STROKE;pedzel.strokeWidth=0.8f;c.drawCircle(x,y,5.5f,pedzel);pedzel.style=Paint.Style.FILL}
        }
        c.restore()
    }
}
