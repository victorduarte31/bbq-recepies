package com.texasbbq.config;

import com.texasbbq.auth.PasswordService;
import com.texasbbq.recipe.CookingMethod;
import com.texasbbq.recipe.Difficulty;
import com.texasbbq.recipe.Recipe;
import com.texasbbq.recipe.RecipeRepository;
import com.texasbbq.user.Role;
import com.texasbbq.user.User;
import com.texasbbq.user.UserRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class Bootstrap {

    private static final Logger LOG = Logger.getLogger(Bootstrap.class);

    @Inject
    UserRepository userRepository;

    @Inject
    RecipeRepository recipeRepository;

    @Inject
    PasswordService passwordService;

    @ConfigProperty(name = "app.seed.enabled", defaultValue = "true")
    boolean seedEnabled;

    @Transactional
    public void onStart(@Observes StartupEvent ev) {
        if (!seedEnabled) return;
        if (userRepository.count() > 0) return;

        LOG.info("Seedando dados demo (usuários + receitas)...");

        User chef = newUser("Chef Pitmaster", "chef@bbq.tex", "churrasco123", Role.PITMASTER);
        User visitor = newUser("Visitante", "visitante@bbq.tex", "123456", Role.USER);
        userRepository.persist(chef, visitor);

        recipeRepository.persist(
                recipe("Brisket Defumado Clássico",
                        "O rei do churrasco texano: peito bovino defumado lentamente com casca crocante e interior macio.",
                        "Peito bovino (brisket)", CookingMethod.SMOKED, Difficulty.HARD, 30, 720, 12,
                        List.of(
                                "1 peça de brisket (5-6 kg)",
                                "4 colheres de sopa de sal grosso",
                                "4 colheres de sopa de pimenta-do-reino moída",
                                "2 colheres de sopa de páprica defumada",
                                "Lascas de madeira de carvalho ou nogueira"
                        ),
                        List.of(
                                "Retire o excesso de gordura, deixando uma camada de cerca de 6 mm.",
                                "Misture sal, pimenta e páprica para o \"Texas rub\" e cubra toda a peça.",
                                "Pré-aqueça o defumador a 110°C com madeira de carvalho.",
                                "Defume por aproximadamente 8 horas até atingir 75°C de temperatura interna.",
                                "Embrulhe em papel manteiga e continue até 93°C.",
                                "Descanse por 1 hora antes de fatiar contra as fibras."
                        ),
                        "https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=1200&q=70",
                        List.of("defumado", "low-and-slow", "tradicional"),
                        chef.id),

                recipe("Costela Suína em Estilo Pit",
                        "Costelinhas marinadas em mostarda e tempero seco, defumadas até a carne se soltar do osso.",
                        "Costela suína (St. Louis cut)", CookingMethod.PIT, Difficulty.MEDIUM, 20, 360, 6,
                        List.of(
                                "2 carrés de costela suína",
                                "Mostarda amarela para untar",
                                "3 colheres de sopa de açúcar mascavo",
                                "2 colheres de sopa de pimenta-do-reino",
                                "2 colheres de sopa de sal grosso",
                                "1 colher de sopa de páprica defumada",
                                "Manteiga e mel para finalizar"
                        ),
                        List.of(
                                "Remova a membrana traseira da costela.",
                                "Unte com mostarda e cubra com o tempero seco.",
                                "Defume a 110°C por 3 horas com madeira de macieira.",
                                "Embrulhe com manteiga, mel e açúcar mascavo por 2 horas.",
                                "Pincele com molho barbecue e finalize por 1 hora sem embrulhar."
                        ),
                        "https://images.unsplash.com/photo-1529193591184-b1d58069ecdd?auto=format&fit=crop&w=1200&q=70",
                        List.of("suína", "defumado", "doce-e-salgado"),
                        chef.id),

                recipe("Picanha em Reverse Sear",
                        "Técnica que combina cocção lenta e selagem agressiva para uma picanha rosada por inteiro.",
                        "Picanha", CookingMethod.REVERSE_SEAR, Difficulty.MEDIUM, 15, 90, 4,
                        List.of(
                                "1 peça de picanha (1,2 kg)",
                                "Sal grosso a gosto",
                                "Pimenta-do-reino moída",
                                "Manteiga com alecrim para finalizar"
                        ),
                        List.of(
                                "Tempere a peça com sal e pimenta com pelo menos 1 hora de antecedência.",
                                "Asse no calor indireto a 110°C até atingir 50°C internos.",
                                "Aqueça a parrilla no máximo e sele cada lado por 2 minutos.",
                                "Pincele com manteiga aromatizada e descanse por 10 minutos antes de fatiar."
                        ),
                        "https://images.unsplash.com/photo-1558030006-450675393462?auto=format&fit=crop&w=1200&q=70",
                        List.of("bovina", "reverse-sear", "rápido"),
                        visitor.id),

                recipe("Linguiça Texana Caseira",
                        "A famosa \"hot link\" texana — temperada com pimenta caiena, mostarda e alho.",
                        "Carne suína moída", CookingMethod.SMOKED, Difficulty.HARD, 60, 180, 8,
                        List.of(
                                "1,5 kg de pernil suíno moído",
                                "500 g de gordura suína",
                                "Tripa natural",
                                "Alho, mostarda em pó, pimenta caiena, páprica",
                                "Sal e pimenta-do-reino"
                        ),
                        List.of(
                                "Misture as carnes geladas com os temperos.",
                                "Embuta nas tripas e amarre em gomos.",
                                "Defume a 100°C com madeira de nogueira por cerca de 3 horas.",
                                "Sirva com pão de fôrma, picles e mostarda."
                        ),
                        "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?auto=format&fit=crop&w=1200&q=70",
                        List.of("embutido", "defumado", "apimentado"),
                        chef.id),

                recipe("Frango ao Estilo Pollo Asado",
                        "Frango marinado em laranja, alho e pimenta — assado na grelha até ficar dourado.",
                        "Frango inteiro", CookingMethod.GRILLED, Difficulty.EASY, 240, 60, 4,
                        List.of(
                                "1 frango inteiro (1,5 kg)",
                                "Suco de 2 laranjas e 2 limões",
                                "4 dentes de alho",
                                "Páprica, cominho, orégano",
                                "Azeite, sal e pimenta"
                        ),
                        List.of(
                                "Bata todos os ingredientes da marinada no liquidificador.",
                                "Marine o frango por pelo menos 4 horas.",
                                "Asse em fogo médio indireto por cerca de 1 hora, virando a cada 15 min.",
                                "Finalize com fogo direto para crocância."
                        ),
                        "https://images.unsplash.com/photo-1598103442097-8b74394b95c6?auto=format&fit=crop&w=1200&q=70",
                        List.of("aves", "cítrico", "rápido"),
                        visitor.id),

                recipe("Beans Texanos",
                        "Acompanhamento clássico — feijão cozido lentamente com bacon, melaço e especiarias.",
                        "Feijão pinto", CookingMethod.PIT, Difficulty.EASY, 20, 240, 8,
                        List.of(
                                "500 g de feijão pinto",
                                "200 g de bacon em cubos",
                                "1 cebola picada",
                                "3 colheres de sopa de melaço",
                                "Mostarda, alho, páprica defumada",
                                "Caldo de legumes"
                        ),
                        List.of(
                                "Doure o bacon e refogue a cebola.",
                                "Adicione o feijão demolhado e os demais ingredientes.",
                                "Cozinhe em fogo baixo por 4 horas, até reduzir.",
                                "Sirva quente como acompanhamento."
                        ),
                        "https://images.unsplash.com/photo-1600628421066-f6bda6a7b976?auto=format&fit=crop&w=1200&q=70",
                        List.of("acompanhamento", "vegetariano-opcional"),
                        chef.id)
        );

        LOG.info("Seed concluído: %d usuários e %d receitas.".formatted(
                userRepository.count(), recipeRepository.count()));
    }

    private User newUser(String name, String email, String password, Role role) {
        User u = new User();
        u.id = UUID.randomUUID();
        u.name = name;
        u.email = email;
        u.passwordHash = passwordService.hash(password);
        u.role = role;
        u.createdAt = OffsetDateTime.now();
        return u;
    }

    private Recipe recipe(String title, String description, String cut,
                          CookingMethod method, Difficulty difficulty,
                          int prep, int cook, int servings,
                          List<String> ingredients, List<String> steps,
                          String imageUrl, List<String> tags, UUID authorId) {
        Recipe r = new Recipe();
        r.id = UUID.randomUUID();
        r.title = title;
        r.description = description;
        r.cut = cut;
        r.method = method;
        r.difficulty = difficulty;
        r.prepTimeMin = prep;
        r.cookTimeMin = cook;
        r.servings = servings;
        r.imageUrl = imageUrl;
        r.authorId = authorId;
        r.createdAt = OffsetDateTime.now();
        r.ingredients = new ArrayList<>(ingredients);
        r.steps = new ArrayList<>(steps);
        r.tags = new HashSet<>(tags);
        return r;
    }
}
