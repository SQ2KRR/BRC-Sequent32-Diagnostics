"""Minimalny katalog odczytowy z dotychczasowego lokalnego pakietu D08."""
import json, zipfile, pathlib, sys
root=pathlib.Path(sys.argv[1])
with zipfile.ZipFile(root/"BRC_Android_32_1_1_0_540_RC1_Projekt.zip") as z:
    profil="24c065cf379151200513922c72a159f97997354b898fbe550f314667e469734d"
    nazwy=[n for n in z.namelist() if n.endswith("/"+profil+"/pomiary.json")]
    assert len(nazwy)==1
    rekordy=json.loads(z.read(nazwy[0]))["rekordy"]
pola=[r["dane"]["definicja"] for r in rekordy if r["dane"]["definicja"]["odczyt_mozliwy_po_weryfikacji"]]
assert len(rekordy)==99 and len(pola)==59
assert len({p["id_brc"] for p in pola})==59
typy={"UBYTE":(1,False),"SBYTE":(1,True),"UWORD":(2,False),"SWORD":(2,True),"ULONG":(4,False),"SLONG":(4,True)}
etykiety={4:"Przełącznik LPG",5:"Stan zasilania",6:"Ciśnienie gazu P1",7:"Ciśnienie MAP",8:"Temperatura cieczy",9:"Temperatura gazu",11:"Sygnał poziomu gazu",12:"Czas wtrysku benzyny",13:"Czas wtrysku gazu",14:"Obroty silnika",15:"Sonda lambda 1",16:"Sonda lambda 2 (alias)",18:"Napięcie zasilania ECU",19:"Napięcie ALIMS",23:"Licznik usterek",24:"Zegar ECU",28:"Napięcie KEY",29:"Różnica ciśnień",30:"Stan silnika",31:"Aktywne wtryski benzyny",32:"Licznik opóźnienia przełączenia",56:"Wysterowanie wtrysku benzyny",57:"Wysterowanie wtrysku gazu",62:"Wyjście emulatora sondy",68:"Kąt wyprzedzenia",69:"Ciśnienie barometryczne",70:"Temperatura powietrza",96:"Dane przełącznika",97:"Miganie przełącznika",142:"Rezystancja wtryskiwacza",235:"Zgoda na przełączenie na gaz"}
def zapis(p):
    i=p["id_brc"]; n,znak=typy[p["typ_danych"]]; c=p["konwersja"]; a=p["adres_ecu"]
    assert p["kolejnosc_bajtow"]=="MSB_FIRST" and 0<a<=0xFFFFFFFF
    kwadrat=c["rodzaj"]=="FORM"
    if kwadrat:
        assert c["wzor"].replace(" ","")=="(pow(X,2)/1024)-273"
        gain,offset=1/1024,-273
    else:
        assert c["rodzaj"]=="RAT_FUNC"
        w={k:float(v) for k,v in c["wspolczynniki"].items()}
        assert w["a"]==w["d"]==w["e"]==0 and w["b"]!=0 and w["f"]!=0
        gain,offset=w["f"]/w["b"],-w["c"]/w["b"]
    um=p["jednostka"]
    if um=="mV" and i in (15,16,18,19,28):gain/=1000;offset/=1000;um="V"
    return "    Pole("+", ".join([str(i),json.dumps(etykiety.get(i,p["nazwa"]),ensure_ascii=False),str(a),str(n),str(znak).lower(),json.dumps(um,ensure_ascii=False),str(float(gain)),str(float(offset)),str(kwadrat).lower()])+")"
priorytet=[18,8,14,6,7,9,29,12,13,11,15,16,19,28,69,70,56,57,4,5,23,30,31,32,96,97]
kolejnosc={i:n for n,i in enumerate(priorytet)}
pola.sort(key=lambda p:(kolejnosc.get(p["id_brc"],1000),p["id_brc"]))
out=root/"mini/app/src/main/java/pl/brc/mini/KatalogD08.kt"
out.write_text("package pl.brc.mini\n\n// Wygenerowany z dokładnego profilu D08.\ninternal val katalog_d08 = listOf(\n"+",\n".join(map(zapis,pola))+"\n)\n",encoding="utf-8")
print("D08: 59 pól z zegarem, 40 wyłączonych")
