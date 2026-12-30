-- Zestawienie dla podanego PNR. Parametr $1 jest przekazywany przez aplikację.
-- Jeden wiersz odpowiada jednemu uczestnikowi rezerwacji.
SELECT u.id AS uczestnik, l.numer AS lot, r.pnr,
       p.imie, p.nazwisko, b.numer AS bilet,
       o.status AS odprawa, k.numer AS karta, w.czas AS wejscie,
       (SELECT count(*) FROM "Bagaz" g
        WHERE g."uczestnikId" = u.id) AS sztuki_bagazu
FROM "Rezerwacja" r
JOIN "Lot" l           ON l.id = r."lotId"
JOIN "Uczestnik" u     ON u."rezerwacjaId" = r.id
JOIN "Pasazer" p       ON p.id = u."pasazerId"
LEFT JOIN "Bilet" b          ON b."uczestnikId" = u.id
LEFT JOIN "Odprawa" o        ON o."uczestnikId" = u.id
LEFT JOIN "KartaPokladowa" k ON k."odprawaId" = o.id
LEFT JOIN "Wejscie" w        ON w."kartaId" = k.id
WHERE r.pnr = $1
ORDER BY p.nazwisko, p.imie, u.id;
