package com.book.seed;

import com.book.model.domain.Cuisine;
import com.book.model.domain.Difficulty;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** Contenu des cookbooks de démonstration — recettes marocaines écrites en darija. */
final class DemoRecipes {

    private DemoRecipes() {}

    record DemoUser(String fullName, String email) {}

    record DemoStep(String instruction, Integer timerMinutes, List<String> ingredients) {}

    record DemoBook(String chefEmail, String title, String description, Cuisine cuisine, Difficulty difficulty,
                    BigDecimal price, boolean drm, Set<String> tags, String coverFile, List<DemoStep> steps) {}

    record DemoReview(String readerEmail, String bookTitle, int rating, String comment) {}

    /** Mot de passe commun à tous les comptes de démonstration. */
    static final String PASSWORD = "Heirloom@2026";

    static final List<DemoUser> CHEFS = List.of(
            new DemoUser("Chef Fatima Zahra Bennani", "chef.fatima@heirloom.test"),
            new DemoUser("Chef Youssef El Alami", "chef.youssef@heirloom.test")
    );

    static final List<DemoUser> READERS = List.of(
            new DemoUser("Salma Idrissi", "salma@heirloom.test"),
            new DemoUser("Omar Tazi", "omar@heirloom.test")
    );

    static final List<DemoBook> BOOKS = List.of(
            new DemoBook(
                    "chef.fatima@heirloom.test",
                    "Tajine Djaj b L7amd Marked w Zitoun",
                    "Tajine dyal djaj b l7amd marked w zitoun 7mer, kif kaydiro mmwi f dar. "
                            + "Mar9a m3ttra b tchermila, djaj ttayb 7ta kaytfrrq, w riha katjma3 l3a2ila kamla 3la tbla.",
                    Cuisine.MOROCCAN, Difficulty.HOME_COOK, new BigDecimal("49.00"), false,
                    Set.of("tajine", "djaj", "zitoun", "darija"), "tajine.jpg",
                    List.of(
                            new DemoStep("Ghsel djaj mzyan w n99ih, 9tt3o 4 dyal tw9a3. Khllih ychrob l7amd w lmel7 10 d9ay9 bach tmchi rri7a.",
                                    10, List.of("1 djaja beldiya", "1 m3l9a kbira dyal lmel7", "1 l7amda")),
                            new DemoStep("F wa7d zlafa kbira, wjjed tchermila: thoum mhrous, skinjbir, l9rfa, kharqoum, ras l7anout, zit l3oud, 9sbor w ma3dnous mfrom.",
                                    null, List.of("4 fsas dyal thoum", "1 m3l9a skinjbir", "1 m3l9a kharqoum", "1/2 m3l9a l9rfa",
                                            "1 m3l9a ras l7anout", "4 m3al9 zit l3oud", "1 7zma 9sbor w ma3dnous")),
                            new DemoStep("Dhn djaj b tchermila mzyan, w khllih ytchrrb 30 d9i9a. Ila 3ndk lw9t, khllih lil kaml f tllaja.",
                                    30, List.of()),
                            new DemoStep("Frch lbsla m9tt3a ryachat f l9a3 dyal tajine, w rdd 3liha djaj. Zid kas dyal lma w m3l9a dyal zbda.",
                                    null, List.of("2 bslat kbar", "1 kas dyal lma", "1 m3l9a zbda")),
                            new DemoStep("Ghtti tajine w khllih 3la l3afya hadya. Ma t7llch lghtta bzzaf bach tb9a l7rara dakhel.",
                                    45, List.of()),
                            new DemoStep("Zid l7amd marked m9tt3, zitoun 7mer w chwiya dyal 9sbor. Khllih 15 d9i9a 7ta tghlad lmar9a.",
                                    15, List.of("1 l7amda marked", "150 g zitoun 7mer")),
                            new DemoStep("9addm tajine sokhon m3a khobz dyal dar. B saha w ra7a!",
                                    null, List.of("khobz dyal dar"))
                    )),
            new DemoBook(
                    "chef.fatima@heirloom.test",
                    "Bastila Djaj b Louz",
                    "Bastila dyal l3rassat w lmonasabat: wr9a m9rmcha, djaj b lbsla w zafran, bid, w louz m9li b sokkar w l9rfa. "
                            + "Lmalh w l7lou f kas wa7d.",
                    Cuisine.MOROCCAN, Difficulty.PROFESSIONAL, new BigDecimal("89.00"), true,
                    Set.of("bastila", "louz", "monasaba", "darija"), "bastila.jpg",
                    List.of(
                            new DemoStep("Tiyb djaj m3a lbsla mhkouka, zafran, l9rfa, skinjbir, lmel7 w zbda. Zid 2 kisan dyal lma w khllih ytyb mzyan.",
                                    60, List.of("1 djaja (1.5 kg)", "1 kg bsla", "1 qbsa zafran beldi", "1 m3l9a l9rfa",
                                            "1 m3l9a skinjbir", "100 g zbda")),
                            new DemoStep("7yyd djaj, f9ssih w 7yyd l3dam. Khlli lmar9a t9ll 3la l3afya 7ta tghlad.",
                                    15, List.of()),
                            new DemoStep("Zid lbid mkhlot f lmar9a w 7rrk bla ma t7bss 7ta yjmd bhal l3jja.",
                                    5, List.of("8 bidat")),
                            new DemoStep("9li llouz f chwiya dyal zit, w 7kko m3a sokkar w l9rfa.",
                                    10, List.of("300 g louz", "3 m3al9 sokkar", "1 m3l9a l9rfa")),
                            new DemoStep("Dhn tbsil b zbda, frch lwr9a bhal lward, 7tt lbid, djaj w llouz, w sedd bastila b lwr9a.",
                                    null, List.of("500 g wr9a dyal bastila", "50 g zbda mdwwba")),
                            new DemoStep("Dkhl bastila l forno 180 daraja 7ta t7mar w tchqar.",
                                    25, List.of()),
                            new DemoStep("Zwwqha b sokkar glace w l9rfa b chkl dyal chbaka, w 9addmha sokhna.",
                                    null, List.of("sokkar glace"))
                    )),
            new DemoBook(
                    "chef.youssef@heirloom.test",
                    "Chlada Mghribiya Fresh",
                    "Chlada dyal matecha w khyar w felfla, sahla w khfifa, kat9addem m3a ay makla. "
                            + "Sirr dyalha: l7amd fresh w kamoun.",
                    Cuisine.MOROCCAN, Difficulty.HOME_COOK, new BigDecimal("19.00"), false,
                    Set.of("chlada", "khodra", "sahla", "darija"), "chlada.jpg",
                    List.of(
                            new DemoStep("Ghsel lkhodra kamla mzyan b lma bared.",
                                    null, List.of("4 matichat", "2 khyar", "1 bsla 7mra", "1 felfla khdra")),
                            new DemoStep("9tt3 lmatecha w lkhyar ryachat sghar bhal bhal.",
                                    null, List.of()),
                            new DemoStep("9tt3 lbsla w lfelfla rqaq, w 7yyd zrri3a dyal lfelfla.",
                                    null, List.of()),
                            new DemoStep("F zlafa sghira, khlt zit l3oud, l7amd, lmel7, kamoun w libzar.",
                                    null, List.of("3 m3al9 zit l3oud", "1 l7amda", "1/2 m3l9a kamoun", "lmel7 w libzar")),
                            new DemoStep("Jma3 kolchi, zid 9sbor mfrom, w khlli chlada f tllaja 15 d9i9a 9bl ma t9addmha.",
                                    15, List.of("1/2 7zma 9sbor"))
                    )),
            new DemoBook(
                    "chef.youssef@heirloom.test",
                    "Djaj M3ammer b Cha3riya w Louz",
                    "Djaja kamla m3ammra b cha3riya, zbib w louz, mtiyba b zafran w smen, w mchqqra f forno. "
                            + "Tbsil dyal l3id w ljem3a.",
                    Cuisine.MOROCCAN, Difficulty.ENTHUSIAST, new BigDecimal("59.00"), false,
                    Set.of("djaj", "cha3riya", "l3id", "darija"), "djaj-m3ammer.jpg",
                    List.of(
                            new DemoStep("Fwwer cha3riya f lkskas 10 d9ay9, w dhnha b zbda.",
                                    10, List.of("250 g cha3riya", "50 g zbda")),
                            new DemoStep("Khlt cha3riya m3a zbib, louz m9li, l9rfa w chwiya dyal sokkar.",
                                    null, List.of("100 g zbib", "150 g louz m9li", "1 m3l9a l9rfa", "2 m3al9 sokkar")),
                            new DemoStep("N99i djaja, w dhnha b tchermila: thoum, skinjbir, zafran, smen w lmel7.",
                                    null, List.of("1 djaja beldiya kamla", "3 fsas thoum", "1 m3l9a skinjbir",
                                            "1 qbsa zafran", "1 m3l9a smen")),
                            new DemoStep("3mmer djaja b cha3riya, w khiyyt l7al9 b lkhit bach maykhrjch l3mmara.",
                                    null, List.of()),
                            new DemoStep("Tiyb djaja f l9edra m3a lbsla w kas dyal lma, 3la l3afya hadya.",
                                    50, List.of("2 bslat", "1 kas dyal lma")),
                            new DemoStep("Dkhlha l forno 200 daraja bach t7mar w tchqar men lfo9.",
                                    20, List.of()),
                            new DemoStep("9addm djaj m3ammer f tbsil kbir, w dor bih ba9i cha3riya. B saha!",
                                    null, List.of())
                    ))
    );

    static final List<DemoReview> REVIEWS = List.of(
            new DemoReview("salma@heirloom.test", "Tajine Djaj b L7amd Marked w Zitoun", 5, "Tajine bnin bzzaf, l3a2ila kamla 3jbha. Tchermila hiya hadik!"),
            new DemoReview("salma@heirloom.test", "Bastila Djaj b Louz", 5, "Bastila kif dyal jdda, chapeau l chef Fatima."),
            new DemoReview("salma@heirloom.test", "Chlada Mghribiya Fresh", 4, "Sahla w fresh, zdt chwiya dyal zitoun."),
            new DemoReview("omar@heirloom.test", "Tajine Djaj b L7amd Marked w Zitoun", 4, "Ttayb, walakin khllito 10 d9ay9 zayda bach tghlad lmar9a."),
            new DemoReview("omar@heirloom.test", "Djaj M3ammer b Cha3riya w Louz", 5, "Cha3riya m3a louz w zbib... wa3r! Tbsil dyal l3id b sa7."),
            new DemoReview("omar@heirloom.test", "Chlada Mghribiya Fresh", 5, "Ahsan chlada m3a lmchoui.")
    );
}
