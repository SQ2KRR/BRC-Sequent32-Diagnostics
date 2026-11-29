package pl.brc.mini
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
class WykresKanal(context:Context,private val kolor:Int,private val siatka:Int,private val szary:Int,private val brak_probek:String,private val locale:Locale):View(context){
    private val p=Paint(Paint.ANTI_ALIAS_FLAG)
    private var dane:List<Punkt> = emptyList()
    private var koniec=0L
    private var zakres=30000L
    private val gestosc=resources.displayMetrics.density
    fun ustaw(d:List<Punkt>,teraz:Long,okno:Long){dane=d;koniec=teraz;zakres=okno;invalidate()}
    private fun napis(c:Canvas,s:String,x:Float,y:Float,r:Float,barwa:Int){
        p.style=Paint.Style.FILL;p.color=barwa;p.textSize=r*gestosc;c.drawText(s,x,y,p)
    }
    override fun onDraw(c:Canvas){
        super.onDraw(c)
        val l=62*gestosc;val r=width-12*gestosc;val g=12*gestosc;val d=height-28*gestosc
        if(r<=l||d<=g)return
        val v=dane.mapNotNull{it.wartosc?.takeIf{w->w.isFinite()}}
        val min=v.minOrNull()?:0.0;val maxv=v.maxOrNull()?:1.0
        val marg=max((maxv-min)*0.08,max(abs(maxv)*0.005,0.01))
        val a=min-marg;val b=maxv+marg
        fun x(t:Long)=l+(t-(koniec-zakres)).toFloat()/zakres*(r-l)
        fun y(w:Double)=d-((w-a)/(b-a)).toFloat()*(d-g)
        for(i in 0..4){
            p.strokeWidth=gestosc;p.color=siatka;p.style=Paint.Style.STROKE
            val yy=g+(d-g)*i/4;c.drawLine(l,yy,r,yy,p)
            val xx=l+(r-l)*i/4;c.drawLine(xx,g,xx,d,p)
            napis(c,String.format(locale,"%.4g",b-(b-a)*i/4),4*gestosc,yy+4*gestosc,10f,szary)
        }
        napis(c,"-"+zakres/1000+" s",l,d+18*gestosc,11f,szary)
        napis(c,"0 s",r-22*gestosc,d+18*gestosc,11f,szary)
        if(v.isEmpty()){napis(c,brak_probek,l+8*gestosc,(g+d)/2,14f,szary);return}
        c.save();c.clipRect(l,g,r,d)
        p.color=kolor;p.strokeWidth=2.3f*gestosc;p.style=Paint.Style.STROKE
        var poprzedni:Punkt?=null
        for(w in dane){
            val z=w.wartosc;val st=poprzedni
            if(z!=null&&z.isFinite()){
                if(st!=null&&st.wartosc!=null&&w.ms-st.ms in 0..5000)c.drawLine(x(st.ms),y(st.wartosc),x(w.ms),y(z),p)
                else c.drawCircle(x(w.ms),y(z),2.2f*gestosc,p)
                poprzedni=w
            }else poprzedni=null
        }
        c.restore()
    }
}
