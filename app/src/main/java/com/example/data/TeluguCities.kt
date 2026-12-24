package com.example.data

import com.example.model.TeluguCity

object TeluguCities {
    val all: List<TeluguCity> = listOf(
        // Telangana
        TeluguCity("hyderabad", "Hyderabad", "హైదరాబాద్", 17.3850, 78.4867),
        TeluguCity("secunderabad", "Secunderabad", "సికింద్రాబాద్", 17.4399, 78.4983),
        TeluguCity("warangal", "Warangal", "వరంగల్", 17.9689, 79.5941),
        TeluguCity("karimnagar", "Karimnagar", "కరీంనగర్", 18.4386, 79.1288),
        TeluguCity("nizamabad", "Nizamabad", "నిజామాబాద్", 18.6725, 78.0941),
        TeluguCity("khammam", "Khammam", "ఖమ్మం", 17.2473, 80.1514),
        TeluguCity("nalgonda", "Nalgonda", "నల్గొండ", 17.0575, 79.2684),
        TeluguCity("mahbubnagar", "Mahbubnagar", "మహబూబ్‌నగర్", 16.7488, 78.0035),
        TeluguCity("adilabad", "Adilabad", "ఆదిలాబాద్", 19.6641, 78.5320),
        TeluguCity("siddipet", "Siddipet", "సిద్దిపేట", 18.1018, 78.8520),
        TeluguCity("suryapet", "Suryapet", "సూర్యాపేట", 17.1315, 79.6337),
        TeluguCity("miryalaguda", "Miryalaguda", "మిర్యాలగూడ", 16.8726, 79.5625),
        TeluguCity("mancherial", "Mancherial", "మంచిర్యాల", 18.8679, 79.4639),
        TeluguCity("sangareddy", "Sangareddy", "సంగారెడ్డి", 17.6140, 78.0816),
        TeluguCity("ramagundam", "Ramagundam", "రామగుండం", 18.7557, 79.4740),
        TeluguCity("kothagudem", "Kothagudem", "కొత్తగూడెం", 17.5513, 80.6194),
        TeluguCity("sircilla", "Sircilla", "సిరిసిల్ల", 18.3879, 78.8077),
        TeluguCity("medak", "Medak", "మెదక్", 18.0466, 78.2608),
        TeluguCity("kamareddy", "Kamareddy", "కామారెడ్డి", 18.3204, 78.3424),
        TeluguCity("jagtial", "Jagtial", "జగిత్యాల", 18.7907, 78.9120),
        TeluguCity("bhadrachalam", "Bhadrachalam", "భద్రాచలం", 17.6688, 80.8936),
        TeluguCity("jadcherla", "Jadcherla", "జడ్చర్ల", 16.7623, 78.1332),

        // Andhra Pradesh
        TeluguCity("vijayawada", "Vijayawada", "విజయవాడ", 16.5062, 80.6480),
        TeluguCity("visakhapatnam", "Visakhapatnam", "విశాఖపట్నం", 17.6868, 83.2185),
        TeluguCity("guntur", "Guntur", "గుంటూరు", 16.3067, 80.4365),
        TeluguCity("tirupati", "Tirupati", "తిరుపతి", 13.6288, 79.4192),
        TeluguCity("rajahmundry", "Rajahmundry", "రాజమండ్రి", 17.0005, 81.8040),
        TeluguCity("kakinada", "Kakinada", "కాకినాడ", 16.9891, 82.2475),
        TeluguCity("nellore", "Nellore", "నెల్లూరు", 14.4426, 79.9865),
        TeluguCity("kurnool", "Kurnool", "కర్నూలు", 15.8281, 78.0373),
        TeluguCity("kadapa", "Kadapa", "కడప", 14.4673, 78.8242),
        TeluguCity("anantapur", "Anantapur", "అనంతపురం", 14.6819, 77.6006),
        TeluguCity("eluru", "Eluru", "ఏలూరు", 16.7107, 81.0952),
        TeluguCity("ongole", "Ongole", "ఒంగోలు", 15.5057, 80.0499),
        TeluguCity("chittoor", "Chittoor", "చిత్తూరు", 13.2172, 79.1003),
        TeluguCity("vizianagaram", "Vizianagaram", "విజయనగరం", 18.1067, 83.3956),
        TeluguCity("srikakulam", "Srikakulam", "శ్రీకాకుళం", 18.2949, 83.8938),
        TeluguCity("machilipatnam", "Machilipatnam", "మచిలీపట్నం", 16.1875, 81.1389),
        TeluguCity("tenali", "Tenali", "తెనాలి", 16.2428, 80.6400),
        TeluguCity("bhimavaram", "Bhimavaram", "భీమవరం", 16.5449, 81.5212),
        TeluguCity("nandyal", "Nandyal", "నంద్యాల", 15.4777, 78.4836),
        TeluguCity("proddatur", "Proddatur", "ప్రొద్దుటూరు", 14.7502, 78.5481),
        TeluguCity("hindupur", "Hindupur", "హిందూపురం", 13.8281, 77.4914),
        TeluguCity("tadepalligudem", "Tadepalligudem", "తాడేపల్లిగూడెం", 16.8147, 81.5270),
        TeluguCity("amalapuram", "Amalapuram", "అమలాపురం", 16.5787, 82.0061),
        TeluguCity("tuni", "Tuni", "తుని", 17.3578, 82.5480),
        TeluguCity("palakollu", "Palakollu", "పాలకొల్లు", 16.5174, 81.7253),
        TeluguCity("damalcheruvu", "Damalcheruvu", "దామలచెరువు", 13.4830, 79.0500),

        // Major Other Indian Cities (Telugu diaspora)
        TeluguCity("bengaluru", "Bengaluru", "బెంగళూరు", 12.9716, 77.5946),
        TeluguCity("chennai", "Chennai", "చెన్నై", 13.0827, 80.2707),
        TeluguCity("mumbai", "Mumbai", "ముంబై", 19.0760, 72.8777),
        TeluguCity("delhi", "New Delhi", "న్యూఢిల్లీ", 28.6139, 77.2090)
    )

    fun byId(id: String): TeluguCity = all.firstOrNull { it.id == id } ?: all.first()
}
