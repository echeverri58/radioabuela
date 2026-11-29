package com.example.model

data class RadioStation(
    val id: String,
    val name: String,
    val streamUrl: String,
    val frequency: String = "",
    val country: String = "Colombia",
    val city: String = "Medellín",
    val description: String = "",
    val favicon: String = "",
    val tags: String = "",
    val isFavorite: Boolean = false
) {
    companion object {
        val RADIO_AUTENTICA_MEDELLIN = RadioStation(
            id = "radio_autentica_medellin_1260",
            name = "Radio Auténtica Medellín",
            streamUrl = "https://virtual2.emisorasvirtuales.com:8140/live",
            frequency = "1260 AM",
            country = "Colombia",
            city = "Medellín",
            description = "Cadena Radial Auténtica - Una voz de bendición para Medellín y el mundo",
            tags = "Cristiana, Noticias, Devocional, Medellín",
            isFavorite = true
        )

        val DEFAULT_STATIONS = listOf(
            RADIO_AUTENTICA_MEDELLIN,
            RadioStation(
                id = "radio_autentica_bogota",
                name = "Radio Auténtica Bogotá",
                streamUrl = "http://real2.streaming-co.com:8435/;",
                frequency = "540 AM",
                country = "Colombia",
                city = "Bogotá",
                description = "Cadena Radial Auténtica Bogotá 540 AM",
                tags = "Cristiana, Noticias, 540 AM"
            ),
            RadioStation(
                id = "caracol_colombia",
                name = "Caracol Radio",
                streamUrl = "https://stream.caracol.com.co/caracol.mp3",
                frequency = "100.9 FM",
                country = "Colombia",
                city = "Medellín / Nacional",
                description = "Cadena básica Caracol Radio Colombia",
                tags = "Noticias, Deportes, Opinión"
            ),
            RadioStation(
                id = "blu_radio",
                name = "Blu Radio",
                streamUrl = "https://stream.bluradio.com/blu.mp3",
                frequency = "89.9 FM",
                country = "Colombia",
                city = "Nacional",
                description = "La nueva alternativa de la radio colombiana",
                tags = "Noticias, Actualidad, Opinión"
            ),
            RadioStation(
                id = "radionica_rtvc",
                name = "Radiónica RTVC",
                streamUrl = "https://streaming.rtvc.gov.co/radionica_aac",
                frequency = "99.9 FM",
                country = "Colombia",
                city = "Medellín / Bogotá",
                description = "Radio pública cultural y juvenil de Colombia",
                tags = "Cultura, Rock, Música Colombiana"
            ),
            RadioStation(
                id = "radio_nacional_colombia",
                name = "Radio Nacional de Colombia",
                streamUrl = "https://streaming.rtvc.gov.co/radionacional_aac",
                frequency = "570 AM",
                country = "Colombia",
                city = "Medellín / Nacional",
                description = "La voz de las regiones y la paz",
                tags = "Pública, Tradición, Noticias"
            ),
            RadioStation(
                id = "bbc_world_service",
                name = "BBC World Service",
                streamUrl = "https://stream.live.vc.bbcmedia.co.uk/bbc_world_service",
                frequency = "Internacional",
                country = "Reino Unido",
                city = "Londres",
                description = "The world's leading international broadcaster",
                tags = "News, Global, English"
            ),
            RadioStation(
                id = "cadena_ser_espana",
                name = "Cadena SER",
                streamUrl = "https://playerservices.streamtheworld.com/api/livestream-redirect/CADENASER.mp3",
                frequency = "105.4 FM",
                country = "España",
                city = "Madrid",
                description = "Líder de la radio en español",
                tags = "Noticias, Tertulia, Deportes"
            ),
            RadioStation(
                id = "rfi_espanol",
                name = "RFI Español",
                streamUrl = "https://rfienespagnol64k.ice.infomaniak.ch/rfienespagnol-64.mp3",
                frequency = "Internacional",
                country = "Francia",
                city = "París",
                description = "Radio Francia Internacional en español",
                tags = "Noticias Internacionales, Cultura"
            ),
            RadioStation(
                id = "kexp_seattle",
                name = "KEXP 90.3 FM",
                streamUrl = "https://kexp.streamguys1.com/kexp160.mp3",
                frequency = "90.3 FM",
                country = "Estados Unidos",
                city = "Seattle",
                description = "Where the music matters - Independent music radio",
                tags = "Indie, Alternative, Global"
            )
        )
    }
}
