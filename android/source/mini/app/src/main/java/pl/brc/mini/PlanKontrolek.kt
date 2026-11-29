package pl.brc.mini

/** MOB10-02, S741-04/05: obie maski muszą pochodzić z jednej ramki.
 * Przesunięcie tylko w ramach już wybranych pól: bez zmiany liczby pomiarów. */
object PlanKontrolek {
    fun razem(pola:List<Pole>,poczatek:Int,identyfikatory:List<Int>):List<Pole>{
        if(identyfikatory.size!=2||identyfikatory.distinct().size!=2||poczatek !in 0..pola.size)return pola
        val koniec=minOf(poczatek+23,pola.size)
        if(koniec-poczatek<2)return pola
        val pozycje=identyfikatory.map{id->pola.indexOfFirst{it.id==id&&it.bajty==1&&!it.znak&&it.gain==1.0&&it.offset==0.0&&!it.kwadrat}}
        if(pozycje.any{it<poczatek})return pola
        if(pozycje.all{it<koniec})return pola
        // Nie naruszamy początku grupy, zawierającego priorytetowe pomiary.
        val wynik=pola.toMutableList()
        for((i,id) in identyfikatory.withIndex()){
            val cel=koniec-2+i
            val zrodlo=wynik.indexOfFirst{it.id==id}
            val zamiana=wynik[cel];wynik[cel]=wynik[zrodlo];wynik[zrodlo]=zamiana
        }
        return wynik
    }
}
