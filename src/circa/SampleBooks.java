package circa;

import circa.controller.AdminController;
import circa.controller.Result;
import circa.model.Book;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SampleBooks {
    private static final Path MARKER = Paths.get("data", "library_books_v2.txt");
    private static final Path COVERS_MARKER = Paths.get("data", "library_covers_done.txt");
    private static final int MIN_COPIES = 2;
    private static final int MAX_COPIES = 8;
    private static final java.util.Random RANDOM = new java.util.Random();

    private static final String[][] BOOKS = {
        {"S001", "Noli Me Tangere", "Jose Rizal", "9780142437629", "Filipino Classics", "1887-03-29",
            "Penguin Classics", "English", "480",
            "Crisostomo Ibarra returns to the Philippines after seven years of study in Europe. He hopes to build a school in San Diego, but he soon collides with the powerful friars who control the town. The novel follows his romance with Maria Clara while exposing the cruelty and hypocrisy of Spanish colonial rule. Characters such as Elias, Sisa and Padre Damaso show how every level of society suffers under an unjust system. Written to awaken Filipino readers, it became one of the most influential books in the nation's history."},
        {"S002", "El Filibusterismo", "Jose Rizal", "9780143106616", "Filipino Classics", "1891-09-18",
            "Penguin Classics", "English", "336",
            "Thirteen years after the events of the first novel, Crisostomo Ibarra returns disguised as the wealthy jeweler Simoun. He has abandoned hope of peaceful reform and secretly plans a violent revolution against the colonial government. Basilio, Isagani and Padre Florentino are drawn into the schemes as Simoun manipulates corrupt officials to speed the collapse of the regime. His plot centers on a wedding feast where a hidden lamp is meant to destroy the guests. The book is darker and angrier than its predecessor and asks whether revolution can ever be justified."},
        {"S003", "Pride and Prejudice", "Jane Austen", "9780141439518", "Romance", "1813-01-28",
            "Penguin Classics", "English", "480",
            "Elizabeth Bennet is the intelligent second daughter of a family whose estate can only pass to a male relative. When the wealthy Mr Darcy arrives in the neighborhood, his pride and her quick judgment lead to a bad first impression. Misunderstandings, the charming Mr Wickham and the scandal of her sister Lydia complicate every attempt at understanding. Elizabeth and Darcy are forced to examine their own faults before they can see each other clearly. The novel remains a sharp and witty study of class, marriage and self-knowledge."},
        {"S004", "Alice's Adventures in Wonderland", "Lewis Carroll", "9780141439761", "Fantasy", "1865-11-26",
            "Penguin Classics", "English", "192",
            "A bored young girl named Alice follows a waistcoated White Rabbit down a rabbit hole. She lands in a strange world where she shrinks and grows after eating and drinking curious things. Along the way she meets the Cheshire Cat, the Mad Hatter, the March Hare and the furious Queen of Hearts. Every conversation twists logic and language into nonsense that Alice struggles to answer. The story ends at a chaotic trial that Alice finally escapes by waking from her dream."},
        {"S005", "Frankenstein", "Mary Shelley", "9780141439471", "Horror", "1818-01-01",
            "Penguin Classics", "English", "288",
            "Victor Frankenstein is a young scientist obsessed with discovering the secret of life. He assembles a living creature from parts of the dead and brings it to life, then flees in horror at what he has made. The abandoned creature learns language and feeling on its own but is rejected by everyone it meets. Bitter and lonely, it demands that Victor create a companion for it and turns to vengeance when he refuses. The novel is a classic warning about ambition, responsibility and the cost of cruelty."},
        {"S006", "Dracula", "Bram Stoker", "9780141439846", "Horror", "1897-05-26",
            "Penguin Classics", "English", "488",
            "Jonathan Harker travels to Transylvania to help Count Dracula arrange the purchase of a house in England. He soon realizes that he is a prisoner in the castle and that his host is a vampire. Dracula sails to England and begins to prey on Lucy Westenra and then on Harker's fiancee Mina. Professor Van Helsing leads a small band of friends who combine science, faith and courage to hunt the Count. Told through letters, diaries and newspaper clippings, the novel created the template for modern vampire fiction."},
        {"S007", "Sense and Sensibility", "Jane Austen", "9780141439662", "Romance", "1811-10-30",
            "Penguin Classics", "English", "409",
            "After their father dies, Elinor and Marianne Dashwood are left with little money and move to a cottage in Devon. Elinor is calm and practical, while Marianne is passionate and ready to trust her feelings completely. Both sisters fall in love, and both are disappointed by men who are not what they seem. Their different ways of coping with heartbreak test their bond and their characters. The novel balances sharp social comedy with a thoughtful look at reason and emotion."},
        {"S008", "Emma", "Jane Austen", "9780141439587", "Romance", "1815-12-23",
            "Penguin Classics", "English", "474",
            "Emma Woodhouse is a clever and wealthy young woman who enjoys arranging marriages for the people around her. She takes the humble Harriet Smith under her wing and tries to match her with a suitable husband. Her schemes go badly wrong and hurt the people she means to help. Her old friend Mr Knightley is the one person who tells her honestly when she is mistaken. Emma learns humility and discovers where her own heart truly lies."},
        {"S009", "Jane Eyre", "Charlotte Bronte", "9780141441146", "Classic Literature", "1847-10-16",
            "Penguin Classics", "English", "532",
            "Jane Eyre grows up as an orphan, first mistreated by her aunt and then sent to the harsh Lowood school. She becomes a governess at Thornfield Hall, where she meets the brooding and secretive Mr Rochester. They fall in love, but a dark secret hidden in the house threatens their future together. Jane leaves, endures poverty and finds new family before she must decide whether to return. The novel is a powerful story of independence, moral courage and equality in love."},
        {"S010", "Wuthering Heights", "Emily Bronte", "9780141439556", "Classic Literature", "1847-12-01",
            "Penguin Classics", "English", "416",
            "A traveler named Lockwood rents a house on the Yorkshire moors and hears the story of its previous residents from the housekeeper Nelly Dean. Years earlier, the orphan Heathcliff was brought to Wuthering Heights and grew up beside Catherine Earnshaw. Their intense bond is broken when Catherine chooses to marry the wealthy Edgar Linton. Heathcliff returns with money and a burning desire to take revenge on both families. The consequences of that bitterness reach into the next generation."},
        {"S011", "Great Expectations", "Charles Dickens", "9780141439563", "Classic Literature", "1861-08-01",
            "Penguin Classics", "English", "544",
            "Pip is a poor orphan in the Kent marshes who helps a frightened escaped convict one winter night. Later he learns that an unknown benefactor has given him the chance to become a gentleman in London. He leaves his kind friend Joe Gargery behind and falls hopelessly in love with the cold and beautiful Estella. The eccentric Miss Havisham and the lawyer Jaggers are tied to the secrets of his fortune. Pip eventually discovers the true source of his money and what real worth means."},
        {"S012", "Oliver Twist", "Charles Dickens", "9780141439747", "Classic Literature", "1838-02-01",
            "Penguin Classics", "English", "608",
            "Oliver Twist is born in a workhouse and is mistreated from his first days. He runs away to London, where he is taken in by a gang of child thieves led by the cunning Fagin. Despite the criminals around him, Oliver stays honest and gentle at heart. The violent Bill Sikes and the loyal but trapped Nancy bring danger and tragedy into his life. Dickens uses the story to condemn poverty, crime and the neglect of the poor."},
        {"S013", "A Tale of Two Cities", "Charles Dickens", "9780141439600", "Historical Fiction", "1859-04-30",
            "Penguin Classics", "English", "489",
            "The story moves between London and Paris in the years before and during the French Revolution. Dr Manette is released after eighteen years in the Bastille and is reunited with his daughter Lucie. Charles Darnay, a French aristocrat who rejects his family's cruelty, falls in love with Lucie and is soon drawn back to Paris. The lawyer Sydney Carton, who also loves her, bears a strong resemblance to Darnay. The novel builds toward a final act of sacrifice that has become one of literature's most famous endings."},
        {"S014", "Heart of Darkness", "Joseph Conrad", "9780141441672", "Classic Literature", "1899-02-01",
            "Penguin Classics", "English", "123",
            "Marlow tells his companions aboard a boat on the Thames about his journey up the Congo River. He works for a European trading company and is sent to find Kurtz, its most successful ivory agent. As he travels inland he witnesses the cruelty and greed hidden behind the language of progress. Kurtz has become a figure of terrible power among the local people and is gravely ill. The short novel is a haunting study of imperialism and the darkness within human nature."},
        {"S015", "The Picture of Dorian Gray", "Oscar Wilde", "9780141439570", "Classic Literature", "1890-07-01",
            "Penguin Classics", "English", "254",
            "The artist Basil Hallward paints a portrait of the strikingly handsome young Dorian Gray. Influenced by the witty Lord Henry Wotton, Dorian wishes that the portrait would age while he stays young forever. His wish comes true, and he sinks into a life of pleasure and cruelty without any visible mark on his face. Only the painting records the damage of his sins. The novel is a dark meditation on beauty, vanity and conscience."},
        {"S016", "1984", "George Orwell", "9780451524935", "Dystopian", "1949-06-08",
            "Signet Classics", "English", "328",
            "Winston Smith lives in Oceania, where the Party watches every citizen through telescreens and Big Brother is always present. His job is to rewrite old newspaper records so that history always agrees with the Party. Winston secretly begins to rebel by keeping a diary and starting a forbidden love affair with Julia. They seek out an underground resistance but find that the Party's reach is greater than they imagined. The novel remains a chilling warning about surveillance, propaganda and the loss of truth."},
        {"S017", "Animal Farm", "George Orwell", "9780451526342", "Dystopian", "1945-08-17",
            "Signet Classics", "English", "144",
            "The animals of Manor Farm drive out their careless human owner and take control of the farm. They write seven commandments and promise a fair and equal society for every animal. The clever pigs Snowball and Napoleon soon fight for leadership, and Napoleon uses his dogs to seize power. Little by little the commandments are rewritten until the pigs live exactly like the humans they replaced. This short fable is a sharp satire of totalitarian rule and corrupted revolutions."},
        {"S018", "Brave New World", "Aldous Huxley", "9780060850524", "Dystopian", "1932-01-01",
            "Harper Perennial", "English", "288",
            "In a future World State, people are manufactured in hatcheries and sorted into castes before birth. Citizens are kept content by conditioning, casual pleasure and a drug called soma. Bernard Marx, an unhappy member of the upper caste, brings back a man known as the Savage from a reservation outside the system. John the Savage is horrified by a society that has given up family, art and deep feeling for comfort. The novel asks how much freedom people are willing to trade for happiness."},
        {"S019", "Fahrenheit 451", "Ray Bradbury", "9781451673319", "Science Fiction", "1953-10-19",
            "Simon & Schuster", "English", "249",
            "Guy Montag is a fireman in a future America where firemen burn books instead of putting out fires. He believes in his work until a curious young neighbor named Clarisse makes him question his empty life. Montag begins to hide books and read them in secret, which puts him in danger from his own captain, Beatty. His wife Mildred stays absorbed in wall-sized television screens and shows little interest in his doubts. The novel is a warning about censorship, distraction and the loss of independent thought."},
        {"S020", "To Kill a Mockingbird", "Harper Lee", "9780061120084", "Classic Literature", "1960-07-11",
            "Harper Perennial Modern Classics", "English", "336",
            "Scout Finch grows up in the small Alabama town of Maycomb during the Great Depression. Her father, the lawyer Atticus Finch, agrees to defend Tom Robinson, a Black man falsely accused of assaulting a white woman. Scout, her brother Jem and their friend Dill watch the town react with prejudice and anger. They are also fascinated by their reclusive neighbor Boo Radley. Told through a child's eyes, the novel is a moving lesson in courage, empathy and justice."},
        {"S021", "The Great Gatsby", "F. Scott Fitzgerald", "9780743273565", "Classic Literature", "1925-04-10",
            "Scribner", "English", "180",
            "Nick Carraway moves to Long Island in the summer of 1922 and lives next door to the mysterious millionaire Jay Gatsby. Gatsby throws extravagant parties in the hope of attracting Daisy Buchanan, the woman he loved years before. Nick helps the two meet again, and their affair draws in Daisy's powerful husband Tom. Beneath the glamour, the novel exposes the emptiness of wealth and the impossibility of recreating the past. It is often called the defining story of the American Dream."},
        {"S022", "Of Mice and Men", "John Steinbeck", "9780140177398", "Classic Literature", "1937-02-25",
            "Penguin Books", "English", "107",
            "George Milton and Lennie Small are migrant workers traveling through California during the Great Depression. Lennie is enormously strong but has a childlike mind, and George looks after him. They dream of buying a small farm where Lennie can tend rabbits. When they find work on a ranch, Lennie's strength and the hostility of the boss's son lead to a terrible accident. The short novel is a tender and tragic story of friendship and broken hopes."},
        {"S023", "The Grapes of Wrath", "John Steinbeck", "9780143039433", "Historical Fiction", "1939-04-14",
            "Penguin Classics", "English", "464",
            "The Joad family loses its Oklahoma farm to drought, debt and the Dust Bowl. They load an old truck and head to California in search of work and a new life. Along the way they suffer death, hunger and the contempt of people who see them as a threat. In California they find low wages, harsh camps and powerful landowners who exploit the desperate. Tom Joad and his mother Ma Joad come to understand that survival depends on standing together."},
        {"S024", "The Catcher in the Rye", "J. D. Salinger", "9780316769488", "Classic Literature", "1951-07-16",
            "Little, Brown and Company", "English", "277",
            "Holden Caulfield tells his story from a rest home after being expelled from his prep school. He wanders through New York City for a few days, meeting teachers, old friends and strangers. Holden hates what he calls phoniness in the adult world and struggles with the death of his younger brother Allie. His only real comfort is his little sister Phoebe. The novel captures the loneliness and confusion of adolescence in a voice that is unforgettable."},
        {"S025", "Lord of the Flies", "William Golding", "9780399501487", "Classic Literature", "1954-09-17",
            "Perigee Books", "English", "208",
            "A group of British schoolboys is stranded on an uninhabited island after a plane crash. At first they elect Ralph as leader and try to keep order with a signal fire and a conch shell. The hunter Jack soon gathers followers who prefer hunting, feasting and fear to rules. Piggy's reason and the boys' sense of civilization slowly collapse. The novel is a grim study of human nature, power and the thin line between order and savagery."},
        {"S026", "The Old Man and the Sea", "Ernest Hemingway", "9780684801223", "Classic Literature", "1952-09-01",
            "Scribner", "English", "127",
            "Santiago is an aging Cuban fisherman who has gone eighty-four days without catching a fish. He sails far out into the Gulf Stream and hooks an enormous marlin. For three days the man and the fish fight a quiet battle of endurance and respect. Santiago brings the marlin back toward shore but sharks attack and tear it apart. The short novel is a simple and moving reflection on pride, perseverance and dignity in defeat."},
        {"S027", "A Farewell to Arms", "Ernest Hemingway", "9780684801469", "Historical Fiction", "1929-09-27",
            "Scribner", "English", "332",
            "Frederic Henry is an American ambulance driver serving with the Italian army during the First World War. He falls in love with the English nurse Catherine Barkley while recovering from a wound. After the Italian retreat at Caporetto he deserts the army and escapes to Switzerland with her. They try to build a peaceful life together as Catherine's pregnancy nears its end. The novel is a stark portrait of love and loss set against the futility of war."},
        {"S028", "Moby-Dick", "Herman Melville", "9780142437247", "Adventure", "1851-10-18",
            "Penguin Classics", "English", "720",
            "Ishmael signs aboard the whaling ship Pequod in search of adventure and a change in his life. He soon learns that Captain Ahab has a single obsession, to hunt down the white whale that took his leg. The crew, including the harpooner Queequeg and the first mate Starbuck, are pulled into Ahab's quest. Between scenes at sea the narrator explains the history, biology and business of whaling in great detail. The novel is both a thrilling sea story and a deep exploration of obsession, fate and nature."},
        {"S029", "The Adventures of Huckleberry Finn", "Mark Twain", "9780142437179", "Classic Literature", "1884-12-10",
            "Penguin Classics", "English", "320",
            "Huck Finn escapes from his abusive father and fakes his own death in a small Missouri town. He meets Jim, an enslaved man who has run away to find freedom. The two drift down the Mississippi River on a raft and meet con men, feuding families and river towns full of folly. As the journey goes on, Huck struggles between what society tells him and what his conscience says about Jim. Twain's novel is a funny and sharp look at friendship, race and moral growth."},
        {"S030", "The Adventures of Tom Sawyer", "Mark Twain", "9780143039563", "Adventure", "1876-06-09",
            "Penguin Classics", "English", "256",
            "Tom Sawyer is a mischievous boy growing up in the Mississippi River town of St Petersburg. He lives with his Aunt Polly and avoids school and chores whenever he can. Tom and his friend Huckleberry Finn witness a murder in a graveyard at night and must decide whether to tell. Later Tom and Becky Thatcher become lost in a cave where the murderer is hiding. The book is a warm and humorous picture of childhood and small-town life in the nineteenth century."},
        {"S031", "The Hobbit", "J. R. R. Tolkien", "9780547928227", "Fantasy", "1937-09-21",
            "Houghton Mifflin Harcourt", "English", "300",
            "Bilbo Baggins is a comfortable hobbit who loves his quiet home in the Shire. The wizard Gandalf persuades him to join thirteen dwarves on a quest to reclaim their treasure from the dragon Smaug. On the road they face trolls, goblins, giant spiders and the creature Gollum. In a dark cave Bilbo finds a magic ring that makes its wearer invisible. By the end of the journey he has become a clever and brave hero."},
        {"S032", "The Fellowship of the Ring", "J. R. R. Tolkien", "9780547928210", "Fantasy", "1954-07-29",
            "Houghton Mifflin Harcourt", "English", "432",
            "Frodo Baggins inherits a ring from his uncle Bilbo and learns that it is the One Ring of the Dark Lord Sauron. The ring must be destroyed in the fires of Mount Doom in the land of Mordor. Frodo sets out with his friend Sam and is joined by a fellowship of men, elves, a dwarf, a wizard and two more hobbits. They face the Black Riders, the mines of Moria and the temptation of the ring's power. The first volume ends with the fellowship broken and Frodo choosing to continue on alone."},
        {"S033", "The Two Towers", "J. R. R. Tolkien", "9780547928203", "Fantasy", "1954-11-11",
            "Houghton Mifflin Harcourt", "English", "352",
            "After the fellowship is broken, Frodo and Sam continue toward Mordor and are followed by the creature Gollum. Aragorn, Legolas and Gimli chase the orcs who have captured Merry and Pippin. The hobbits meet the Ents of Fangorn Forest, who rise against the wizard Saruman. In Rohan, Gandalf returns and helps King Theoden defend his people at the fortress of Helm's Deep. Frodo and Sam meanwhile are led by Gollum toward a dangerous pass into Mordor."},
        {"S034", "The Return of the King", "J. R. R. Tolkien", "9780547928197", "Fantasy", "1955-10-20",
            "Houghton Mifflin Harcourt", "English", "432",
            "The armies of Sauron gather against the great city of Minas Tirith in Gondor. Gandalf and Aragorn lead the free peoples in a desperate battle against overwhelming odds. Frodo and Sam struggle across the barren land of Mordor toward Mount Doom, weakened by the burden of the ring. Gollum's treachery makes the final steps of the quest even more perilous. The story concludes with the fate of Middle-earth and the long journey home for the hobbits."},
        {"S035", "Harry Potter and the Sorcerer's Stone", "J. K. Rowling", "9780590353427", "Fantasy", "1997-06-26",
            "Scholastic", "English", "309",
            "Harry Potter is an orphan raised by unkind relatives until a letter arrives inviting him to Hogwarts School of Witchcraft and Wizardry. He learns that he is famous in the wizarding world for surviving an attack by the dark wizard Voldemort. At school he makes loyal friends in Ron Weasley and Hermione Granger and discovers his talent for flying. The three friends uncover a secret hidden in the castle that someone is trying to steal. The first book begins a story about courage, friendship and the power of love."},
        {"S036", "Harry Potter and the Chamber of Secrets", "J. K. Rowling", "9780439064873", "Fantasy", "1998-07-02",
            "Scholastic", "English", "341",
            "Harry begins his second year at Hogwarts after a warning from a house elf named Dobby. Soon students are found petrified, and a message on the wall says the Chamber of Secrets has been opened. Many students suspect Harry is the heir of Slytherin responsible for the attacks. Harry, Ron and Hermione investigate the history of the school and a mysterious diary. Their search leads to a monster and a dangerous confrontation deep below the castle."},
        {"S037", "Harry Potter and the Prisoner of Azkaban", "J. K. Rowling", "9780439136365", "Fantasy", "1999-07-08",
            "Scholastic", "English", "435",
            "Sirius Black, a prisoner accused of serving Voldemort, escapes from the wizard prison of Azkaban. Harry returns to Hogwarts for his third year, where the prison's guards, the Dementors, watch over the school. He learns that Black is said to be hunting him and begins lessons from the new teacher Professor Lupin. Hermione's secret time-turner and a creature called Buckbeak play a part in the year's events. Harry finally discovers the truth about Sirius Black and about his parents' betrayal."},
        {"S038", "Harry Potter and the Goblet of Fire", "J. K. Rowling", "9780439139601", "Fantasy", "2000-07-08",
            "Scholastic", "English", "734",
            "Hogwarts hosts the Triwizard Tournament, a dangerous competition between three magical schools. Harry's name is mysteriously drawn from the Goblet of Fire even though he is too young to enter. He must face dragons, a lake full of merpeople and a deadly maze while the school doubts him. Ron and Harry quarrel, and Hermione defends her friends and her beliefs. The tournament ends in tragedy and marks the return of Voldemort."},
        {"S039", "Harry Potter and the Order of the Phoenix", "J. K. Rowling", "9780439358071", "Fantasy", "2003-06-21",
            "Scholastic", "English", "870",
            "Harry spends a miserable summer because few people believe that Voldemort has returned. The Ministry of Magic sends the cruel Dolores Umbridge to Hogwarts, where she takes control of the school. Harry secretly teaches a group of students defensive magic and calls the group Dumbledore's Army. He is troubled by strange dreams and by anger that he cannot control. The year builds to a battle at the Ministry of Magic and the loss of someone close to him."},
        {"S040", "Harry Potter and the Half-Blood Prince", "J. K. Rowling", "9780439784542", "Fantasy", "2005-07-16",
            "Scholastic", "English", "652",
            "Voldemort's power grows, and the wizarding world is gripped by fear. Professor Dumbledore gives Harry private lessons that reveal the dark history of Tom Riddle. Harry finds an old potions textbook filled with notes from someone calling himself the Half-Blood Prince. Draco Malfoy behaves suspiciously throughout the year, and Harry becomes certain he is planning something. Friendships, jealousies and first loves complicate the year before a shocking end."},
        {"S041", "Harry Potter and the Deathly Hallows", "J. K. Rowling", "9780545139700", "Fantasy", "2007-07-21",
            "Scholastic", "English", "759",
            "Harry, Ron and Hermione leave Hogwarts to hunt for the Horcruxes that keep Voldemort alive. They travel across Britain in hiding while the dark wizard takes over the Ministry of Magic. The trio learns about the legend of the Deathly Hallows and about secrets in Dumbledore's past. Their friendship is tested by fear, hunger and doubt. The final battle at Hogwarts brings the series to its conclusion."},
        {"S042", "The Lion, the Witch and the Wardrobe", "C. S. Lewis", "9780064471046", "Fantasy", "1950-10-16",
            "HarperCollins", "English", "208",
            "Four siblings named Peter, Susan, Edmund and Lucy are sent to live in a large country house during the Second World War. Lucy discovers a wardrobe that leads to the magical land of Narnia. Narnia is trapped in eternal winter under the rule of the White Witch. The children meet talking animals and learn about the great lion Aslan, who is the true king. Edmund's betrayal brings the siblings into a battle between good and evil."},
        {"S043", "Charlotte's Web", "E. B. White", "9780064400558", "Children's", "1952-10-15",
            "HarperCollins", "English", "184",
            "Wilbur is a young pig who is saved from slaughter by a farm girl named Fern. He is sent to live in the barn of her uncle, where he feels lonely until he meets a clever spider called Charlotte. When Wilbur learns he is to be killed at Christmas, Charlotte promises to save him. She weaves words into her web to convince the farmer that Wilbur is special. The story is a gentle tale of loyalty, friendship and the cycle of life."},
        {"S044", "The Giver", "Lois Lowry", "9780544336261", "Young Adult", "1993-04-26",
            "Houghton Mifflin Harcourt", "English", "240",
            "Jonas lives in a community where everything is orderly and there is no pain, choice or hardship. At twelve he is selected to become the Receiver of Memory, the keeper of the community's past. The old Receiver, now called the Giver, shares memories of color, love, war and loss. Jonas realizes how much has been taken from his people in exchange for safety. He makes a dangerous decision to change the community forever."},
        {"S045", "Hatchet", "Gary Paulsen", "9781416936473", "Adventure", "1987-01-01",
            "Simon & Schuster", "English", "195",
            "Thirteen-year-old Brian Robeson is flying to visit his father when the pilot suffers a heart attack and dies. Brian crashes the plane in a Canadian lake and survives with nothing but a hatchet his mother gave him. He must learn to find food, build shelter and make fire alone in the wilderness. Hunger, insects and a wild moose test his courage. Over fifty-four days he grows from a frightened boy into a resourceful survivor."},
        {"S046", "Holes", "Louis Sachar", "9780440414803", "Young Adult", "1998-08-20",
            "Yearling", "English", "233",
            "Stanley Yelnats is sent to Camp Green Lake, a juvenile detention center in the Texas desert. Every boy there must dig a hole five feet deep and five feet wide each day. Stanley suspects the warden is searching for something buried and begins to uncover the camp's secrets. The story weaves together a family curse, an old crime and the history of a lost lake. The result is a clever and funny novel about luck, friendship and justice."},
        {"S047", "Matilda", "Roald Dahl", "9780142410370", "Children's", "1988-10-01",
            "Puffin Books", "English", "240",
            "Matilda Wormwood is a brilliant young girl who has taught herself to read, but her parents ignore and mock her. At school she meets the kind teacher Miss Honey and the terrifying headmistress Miss Trunchbull. Matilda discovers she has a secret power that lets her move objects with her mind. She uses it to protect her classmates and to help Miss Honey recover what was taken from her. The book celebrates intelligence, kindness and standing up to bullies."},
        {"S048", "Charlie and the Chocolate Factory", "Roald Dahl", "9780142410318", "Children's", "1964-01-17",
            "Puffin Books", "English", "162",
            "Charlie Bucket is a poor boy who lives with his parents and four grandparents in a tiny house. The famous candy maker Willy Wonka announces that five golden tickets hidden in chocolate bars will win a tour of his factory. Charlie finds the last ticket and joins four other children and their parents. Inside the factory each greedy or spoiled child meets a strange fate. Charlie's honesty earns him a surprising reward."},
        {"S049", "The Little Prince", "Antoine de Saint-Exupery", "9780156012195", "Children's", "1943-04-06",
            "Harcourt", "English", "96",
            "A pilot stranded in the Sahara Desert meets a small boy who says he has come from a distant asteroid. The little prince tells of his love for a proud rose and of the strange adults he met while traveling from planet to planet. On Earth he befriends a fox who teaches him what it means to tame someone. The pilot and the prince grow close as the pilot struggles to repair his plane. The story is a poetic reflection on love, loss and seeing with the heart."},
        {"S050", "Where the Wild Things Are", "Maurice Sendak", "9780060254926", "Children's", "1963-01-01",
            "HarperCollins", "English", "48",
            "Max is a young boy who is sent to bed without supper after wearing a wolf suit and causing mischief. His bedroom turns into a forest and he sails to an island full of wild creatures. The monsters crown him king, and he leads them in a wild rumpus. Eventually Max grows lonely and wants to be where someone loves him best. He sails home and finds a warm supper waiting for him."},
        {"S051", "The Hunger Games", "Suzanne Collins", "9780439023481", "Young Adult", "2008-09-14",
            "Scholastic Press", "English", "374",
            "In the nation of Panem, the Capitol forces each of twelve districts to send two teenagers to fight to the death on television. Sixteen-year-old Katniss Everdeen volunteers to take the place of her younger sister Prim. She is taken to the Capitol along with Peeta Mellark, the baker's son who once showed her kindness. In the arena Katniss uses her skill with a bow and her quick thinking to survive. Her defiance begins to inspire hope in a population tired of oppression."},
        {"S052", "Catching Fire", "Suzanne Collins", "9780439023498", "Young Adult", "2009-09-01",
            "Scholastic Press", "English", "391",
            "Katniss and Peeta return home as victors of the Hunger Games but find that the Capitol is angry. President Snow warns Katniss that her act of defiance has sparked unrest in the districts. During a Victory Tour she sees signs of rebellion everywhere she goes. For the next Games the Capitol announces a special edition that sends past victors back into the arena. Katniss must fight again, this time with a plan larger than her own survival."},
        {"S053", "Mockingjay", "Suzanne Collins", "9780439023511", "Young Adult", "2010-08-24",
            "Scholastic Press", "English", "390",
            "Katniss has been rescued from the arena and taken to the hidden District 13, where rebel leaders plan to overthrow the Capitol. They want her to become the Mockingjay, the face of the rebellion. Peeta is held captive in the Capitol and Katniss struggles with grief and guilt. As the war spreads, she learns that the rebel leaders are willing to use her as a symbol at any cost. The final book weighs the price of revolution and the damage that war leaves behind."},
        {"S054", "The Lightning Thief", "Rick Riordan", "9780786838653", "Young Adult", "2005-06-28",
            "Disney Hyperion", "English", "377",
            "Percy Jackson is a twelve-year-old with dyslexia and ADHD who has been expelled from several schools. He discovers that he is the son of a Greek god and is sent to Camp Half-Blood. Percy is accused of stealing Zeus's master lightning bolt, and a war among the gods may follow. With his friends Annabeth and Grover, he travels across America to the Underworld. Along the way he faces monsters from Greek myth in a funny and fast-moving adventure."},
        {"S055", "Divergent", "Veronica Roth", "9780062024039", "Young Adult", "2011-05-03",
            "Katherine Tegen Books", "English", "487",
            "In a future Chicago, society is divided into five factions based on virtues such as bravery and honesty. Sixteen-year-old Beatrice Prior must choose the faction she will join for life. She leaves her family to join the fearless Dauntless and takes the new name Tris. During harsh training she learns that she is Divergent, which makes her dangerous to the leaders. She uncovers a plot that threatens everyone she loves."},
        {"S056", "The Fault in Our Stars", "John Green", "9780525478812", "Young Adult", "2012-01-10",
            "Dutton Books", "English", "313",
            "Hazel Grace Lancaster is a sixteen-year-old who lives with terminal thyroid cancer. At a support group she meets Augustus Waters, a charming cancer survivor. They bond over a novel and travel to Amsterdam to meet its reclusive author. Their relationship teaches both of them about love, loss and the fear of being forgotten. The book is a funny and heartbreaking story about living fully with limited time."},
        {"S057", "The Kite Runner", "Khaled Hosseini", "9781594631931", "Historical Fiction", "2003-05-29",
            "Riverhead Books", "English", "371",
            "Amir grows up in Kabul as the son of a wealthy man and is closest to Hassan, the son of his father's servant. After a kite-flying tournament Amir fails to protect Hassan from a cruel attack and is haunted by his cowardice. The Soviet invasion and later the Taliban force Amir and his father to flee to America. Years later he receives a call that offers him a chance to make amends. The novel follows guilt, friendship and the long road to redemption."},
        {"S058", "Life of Pi", "Yann Martel", "9780156027328", "Adventure", "2001-09-11",
            "Harcourt", "English", "460",
            "Pi Patel is an Indian boy who practices three religions and grows up in his father's zoo in Pondicherry. When the family decides to move to Canada, their ship sinks in the Pacific Ocean. Pi survives on a lifeboat with a hyena, a zebra, an orangutan and a fierce Bengal tiger named Richard Parker. Over many months he learns to share the boat with the tiger and fights hunger and despair. The story ends with a question about truth and belief that readers still debate."},
        {"S059", "The Alchemist", "Paulo Coelho", "9780062315007", "Fiction", "1988-01-01",
            "HarperOne", "English", "208",
            "Santiago is a young Andalusian shepherd who dreams of finding a treasure near the Egyptian pyramids. He sells his flock and sets out across the sea to Africa. In the desert he meets an Englishman who studies alchemy, a woman named Fatima and a wise alchemist. Each person teaches him to listen to his heart and to read the signs of the world. The book is a simple parable about following your personal legend."},
        {"S060", "Don Quixote", "Miguel de Cervantes", "9780060934347", "Classic Literature", "1605-01-16",
            "Ecco", "English", "940",
            "Alonso Quixano is a middle-aged Spanish gentleman who reads so many tales of chivalry that he loses his sanity. He renames himself Don Quixote de la Mancha and sets out as a knight-errant. He takes the farmer Sancho Panza as his squire and imagines windmills to be giants. Their misadventures are both comic and touching as reality keeps breaking into the knight's dreams. Often called the first modern novel, it explores illusion, idealism and friendship."},
        {"S061", "The Diary of a Young Girl", "Anne Frank", "9780553296983", "Biography & Memoir", "1947-06-25",
            "Bantam", "English", "283",
            "Anne Frank receives a diary for her thirteenth birthday in June 1942. A few weeks later her family goes into hiding in a secret annex in Amsterdam to escape the Nazis. For more than two years Anne writes about daily life, fear, family quarrels and her growing hopes. Her entries show a sharp, honest and thoughtful young writer. The family was discovered in 1944, and the diary has become one of the most important records of the Holocaust."},
        {"S062", "Man's Search for Meaning", "Viktor E. Frankl", "9780807014295", "Philosophy", "1946-01-01",
            "Beacon Press", "English", "165",
            "Viktor Frankl was an Austrian psychiatrist who survived several Nazi concentration camps. In the first part of the book he describes daily life in the camps and how prisoners endured unimaginable suffering. He observes that those who kept a sense of purpose were more likely to survive. In the second part he explains logotherapy, his approach to psychology based on the search for meaning. The book argues that meaning can be found even in the worst conditions."},
        {"S063", "Sapiens: A Brief History of Humankind", "Yuval Noah Harari", "9780062316097", "History", "2011-01-01",
            "Harper", "English", "443",
            "Yuval Noah Harari traces the history of the human species from the Stone Age to the present. He argues that the Cognitive Revolution allowed Homo sapiens to cooperate in large numbers through shared stories. The book covers the Agricultural Revolution, the rise of empires, money and religion. It then looks at the Scientific Revolution and the modern world. Harari ends by asking what kind of future humans are creating for themselves."},
        {"S064", "A Brief History of Time", "Stephen Hawking", "9780553380163", "Science", "1988-04-01",
            "Bantam", "English", "212",
            "Stephen Hawking explains the biggest questions of cosmology for general readers. He describes space and time, the expansion of the universe and the Big Bang. The book introduces black holes, light cones and the search for a unified theory of physics. Hawking keeps the mathematics to a minimum and uses clear examples. It became one of the best-selling science books of all time."},
        {"S065", "Cosmos", "Carl Sagan", "9780345539434", "Science", "1980-10-01",
            "Ballantine Books", "English", "396",
            "Carl Sagan takes readers on a tour of the universe and the history of scientific discovery. He moves from the origins of life on Earth to the birth and death of stars. Along the way he honors thinkers such as Kepler, Newton and Hypatia of Alexandria. The book explores the search for life elsewhere and the fragile place of our planet in space. Sagan writes with a sense of wonder that makes science feel deeply human."},
        {"S066", "Atomic Habits", "James Clear", "9780735211292", "Self-Help", "2018-10-16",
            "Avery", "English", "320",
            "James Clear explains how small daily changes can lead to remarkable long-term results. He presents a four-step model of habit formation made up of cue, craving, response and reward. The book shows how to make good habits obvious and attractive and bad habits invisible and difficult. Clear also explains why focusing on identity is more powerful than focusing on goals. Practical stories from athletes, artists and businesses illustrate each idea."},
        {"S067", "Rich Dad Poor Dad", "Robert T. Kiyosaki", "9781612680194", "Business & Finance", "1997-04-01",
            "Plata Publishing", "English", "336",
            "Robert Kiyosaki contrasts the money lessons of his two father figures, his highly educated but financially struggling real father and the wealthy father of his best friend. He argues that people should learn to make their money work for them instead of working only for money. The book explains the difference between assets and liabilities. Kiyosaki encourages readers to build financial education and to consider investing and entrepreneurship. It has become one of the most widely read personal finance books in the world."},
        {"S068", "Crime and Punishment", "Fyodor Dostoevsky", "9780679734505", "Classic Literature", "1866-01-01",
            "Vintage Classics", "English", "551",
            "Rodion Raskolnikov is a poor former student living in a tiny room in Saint Petersburg. He believes that an extraordinary person has the right to commit a crime for a greater good. He murders a greedy pawnbroker and her sister and then sinks into guilt and fear. The detective Porfiry Petrovich slowly closes in, while Raskolnikov finds unexpected compassion in the kind Sonya. The novel is a profound psychological study of conscience and redemption."},
        {"S069", "The Brothers Karamazov", "Fyodor Dostoevsky", "9780374528379", "Classic Literature", "1880-11-01",
            "Farrar, Straus and Giroux", "English", "824",
            "Fyodor Karamazov is a selfish landowner whose three legitimate sons are very different men. Dmitri is passionate and reckless, Ivan is an intellectual skeptic and Alyosha is a gentle novice monk. A bitter rivalry over money and a woman ends with the murder of their father. The trial that follows raises questions about guilt, faith and free will. Dostoevsky's last novel is considered one of the greatest works of world literature."},
        {"S070", "Anna Karenina", "Leo Tolstoy", "9780143035008", "Classic Literature", "1878-01-01",
            "Penguin Classics", "English", "864",
            "Anna Karenina is a married woman in Russian high society who falls in love with the dashing officer Count Vronsky. Her affair scandalizes Saint Petersburg and costs her social standing and her son. Parallel to her story is that of Levin, a landowner who searches for happiness through love, work and faith. Tolstoy follows both characters through joy, jealousy and doubt. The novel is a deep and sympathetic portrait of love, family and society."},
        {"S071", "War and Peace", "Leo Tolstoy", "9781400079988", "Historical Fiction", "1869-01-01",
            "Vintage Classics", "English", "1296",
            "The novel follows five aristocratic Russian families during the Napoleonic wars. Pierre Bezukhov, Prince Andrei Bolkonsky and Natasha Rostova are among its central characters. Their lives are shaped by love, ambition, war and the invasion of Russia in 1812. Tolstoy mixes fictional scenes with detailed accounts of battles such as Austerlitz and Borodino. The book is a vast meditation on history, fate and the search for meaning."},
        {"S072", "Les Miserables", "Victor Hugo", "9780451419439", "Historical Fiction", "1862-04-03",
            "Signet Classics", "English", "1463",
            "Jean Valjean is released from prison after nineteen years for stealing bread and is shunned by everyone except a kind bishop. He breaks his parole and begins a new life under a false name as a respected businessman. The police inspector Javert pursues him relentlessly for years. Valjean adopts the orphan Cosette and becomes caught up in the Paris uprising of 1832. The novel is an epic story of justice, mercy and redemption."},
        {"S073", "The Count of Monte Cristo", "Alexandre Dumas", "9780140449266", "Adventure", "1844-08-28",
            "Penguin Classics", "English", "1276",
            "Edmond Dantes is a young sailor who is about to marry the woman he loves and become captain of his ship. Three jealous men falsely accuse him of treason and he is thrown into the Chateau d'If. In prison he befriends an old priest who teaches him and tells him of a hidden treasure. After fourteen years Edmond escapes, finds the treasure and returns as the mysterious Count of Monte Cristo. He carefully plans revenge on the men who ruined him."},
        {"S074", "The Stranger", "Albert Camus", "9780679720201", "Philosophy", "1942-05-19",
            "Vintage International", "English", "123",
            "Meursault is a French Algerian clerk who shows little emotion at his mother's funeral. In the following days he goes to the beach, begins a relationship with Marie and helps a neighbor in a quarrel. On the beach he kills an Arab man and is arrested. At his trial the court focuses less on the crime than on his lack of grief. The novel is a landmark of existentialist and absurdist thought."},
        {"S075", "One Hundred Years of Solitude", "Gabriel Garcia Marquez", "9780060883287", "Fiction", "1967-05-30",
            "Harper Perennial", "English", "417",
            "The story follows seven generations of the Buendia family in the fictional town of Macondo. Jose Arcadio Buendia founds the town and his descendants live through love, war, plague and magic. Ghosts, prophecies and miracles appear as part of everyday life. Repeated names and cycles of solitude suggest that history is doomed to repeat itself. It is a masterpiece of magical realism and one of the most influential novels of the twentieth century."},
        {"S076", "Love in the Time of Cholera", "Gabriel Garcia Marquez", "9780307389732", "Romance", "1985-12-05",
            "Vintage International", "English", "348",
            "Florentino Ariza falls deeply in love as a young man with Fermina Daza in a Caribbean port city. She marries the respected doctor Juvenal Urbino instead. Florentino waits more than fifty years for another chance, having many affairs but never forgetting her. When Fermina's husband dies, he declares his love once more. The novel is a rich and tender exploration of love that lasts through time and age."},
        {"S077", "Things Fall Apart", "Chinua Achebe", "9780385474542", "Historical Fiction", "1958-06-17",
            "Anchor Books", "English", "209",
            "Okonkwo is a respected warrior and farmer in the Igbo village of Umuofia in Nigeria. He is driven by fear of weakness and failure like his father. A tragic accident forces him into exile for seven years. When he returns, European missionaries and colonial officials have begun to change the village and its traditions. Achebe's novel gives a powerful African view of colonialism and cultural collapse."},
        {"S078", "Beloved", "Toni Morrison", "9781400033416", "Historical Fiction", "1987-09-02",
            "Vintage International", "English", "324",
            "Sethe is a former enslaved woman living in Ohio after the Civil War. She and her daughter Denver are haunted by a spirit in their house at 124 Bluestone Road. When a mysterious young woman named Beloved appears, Sethe is forced to confront the terrible choice she made to protect her children. Paul D, who also lived at Sweet Home, brings back painful memories of their past. Morrison's novel shows how slavery continues to haunt memory and family."},
        {"S079", "The Color Purple", "Alice Walker", "9780156028356", "Historical Fiction", "1982-06-01",
            "Harvest Books", "English", "288",
            "Celie is a poor Black girl in rural Georgia who is abused by the men around her. She writes letters to God and later to her sister Nettie, who is far away in Africa. Through her friendship with the strong singer Shug Avery, Celie finds love and self-respect. She slowly builds independence and a family of her own. The novel is a moving story of resilience and the power of women's friendship."},
        {"S080", "Their Eyes Were Watching God", "Zora Neale Hurston", "9780061120060", "Classic Literature", "1937-09-18",
            "Harper Perennial Modern Classics", "English", "219",
            "Janie Crawford returns to her Florida hometown and tells her friend Pheoby the story of her life. She has been married three times, first to a man chosen by her grandmother and then to the ambitious Joe Starks. With her last husband, Tea Cake, she finally finds a love that treats her as an equal. Hurston writes in vivid Southern dialect that brings the community to life. The novel is a celebration of Black womanhood and the search for self."},
        {"S081", "The Bell Jar", "Sylvia Plath", "9780061148514", "Classic Literature", "1963-01-14",
            "Harper Perennial Modern Classics", "English", "288",
            "Esther Greenwood is a gifted college student who wins a summer internship at a magazine in New York City. Beneath her success she feels lost and trapped by the narrow roles society offers to women. Back home she slides into depression and receives treatment that does not help. Her story follows her time in hospitals and her slow recovery. The novel draws on the author's own experiences and is a frank portrait of mental illness."},
        {"S082", "The Handmaid's Tale", "Margaret Atwood", "9780385490818", "Dystopian", "1985-09-01",
            "Anchor Books", "English", "311",
            "In the Republic of Gilead, a theocratic regime has taken power in what was once the United States. Women have lost their rights and fertile women are forced to serve as handmaids. Offred is assigned to the household of a powerful Commander and his wife. She remembers her old life with her husband and daughter and quietly looks for ways to resist. The novel is a chilling look at oppression, control and survival."},
        {"S083", "Slaughterhouse-Five", "Kurt Vonnegut", "9780385333849", "Science Fiction", "1969-03-31",
            "Dial Press", "English", "275",
            "Billy Pilgrim has become unstuck in time and relives moments of his life out of order. He is a soldier captured in the Second World War and held in Dresden during its firebombing. He also believes he was abducted by aliens called Tralfamadorians who see all time at once. Vonnegut tells the story in a darkly comic and fragmented style. The book is a powerful anti-war novel about memory, trauma and fate."},
        {"S084", "Catch-22", "Joseph Heller", "9781451626650", "Historical Fiction", "1961-10-10",
            "Simon & Schuster", "English", "544",
            "Captain John Yossarian is a bombardier stationed on a Mediterranean island during the Second World War. He wants only to survive, but his commanders keep raising the number of missions the airmen must fly. A rule called Catch-22 says that a man is insane if he wants to keep flying but can be grounded if he asks, yet asking proves he is sane. Heller fills the story with absurd characters and darkly funny logic. The novel is a classic satire of war and bureaucracy."},
        {"S085", "The Road", "Cormac McCarthy", "9780307387899", "Dystopian", "2006-09-26",
            "Vintage", "English", "287",
            "A father and his young son walk through a burned America long after an unnamed catastrophe. Ash covers the land, food is scarce and roving bands of survivors are dangerous. They push a shopping cart along the road toward the coast with only a few possessions and a pistol. The father is determined to protect his son and keep alive the idea that they are the good guys. The novel is a bleak but deeply moving story of love between a parent and child."},
        {"S086", "The Hitchhiker's Guide to the Galaxy", "Douglas Adams", "9780345391803", "Science Fiction", "1979-10-12",
            "Del Rey", "English", "224",
            "Arthur Dent wakes up one morning to find that his house is about to be demolished. His friend Ford Prefect reveals that he is an alien and that the Earth is about to be destroyed to make room for a hyperspace bypass. The two hitch a ride on a spaceship and begin a chaotic journey across the galaxy. They are joined by Zaphod Beeblebrox, Trillian and the depressed robot Marvin. The novel is a hilarious satire packed with absurd ideas and the famous number forty-two."},
        {"S087", "Dune", "Frank Herbert", "9780441013593", "Science Fiction", "1965-08-01",
            "Ace", "English", "535",
            "Paul Atreides is the young heir of a noble family sent to rule the desert planet Arrakis. Arrakis is the only source of the spice melange, the most valuable substance in the universe. A betrayal destroys House Atreides and forces Paul and his mother Jessica to flee into the desert. They find shelter among the Fremen, who see Paul as a prophesied leader. The novel blends politics, ecology and religion in an epic story of power and destiny."},
        {"S088", "Ender's Game", "Orson Scott Card", "9780812550702", "Science Fiction", "1985-01-15",
            "Tor Books", "English", "324",
            "Humanity is preparing for a third war against an alien species known as the Buggers. Andrew Wiggin, called Ender, is a gifted child recruited into Battle School to train as a commander. He excels at the school's zero-gravity war games but is isolated from other children. As the training grows harder, Ender is pushed toward a final test that he does not understand. The novel raises hard questions about childhood, war and responsibility."},
        {"S089", "Foundation", "Isaac Asimov", "9780553293357", "Science Fiction", "1951-05-01",
            "Bantam Spectra", "English", "255",
            "Hari Seldon is a mathematician who uses psychohistory to predict that the Galactic Empire will fall. He foresees thirty thousand years of darkness unless a foundation can preserve human knowledge. A small group of scholars is sent to the remote planet Terminus to write an encyclopedia. As the Empire weakens, the Foundation must use trade, religion and politics to survive. The book is a landmark of classic science fiction about the rise and fall of civilizations."},
        {"S090", "I, Robot", "Isaac Asimov", "9780553382563", "Science Fiction", "1950-12-02",
            "Bantam Spectra", "English", "224",
            "The book is a collection of linked stories about the development of robots and the Three Laws of Robotics. Dr Susan Calvin, a robopsychologist, recalls cases in which robots behave in unexpected ways. Each story shows how logical rules can lead to strange or troubling results. The tales explore trust, control and what it means to be human. Together they trace the growth of robots from simple helpers to powerful thinkers."},
        {"S091", "Neuromancer", "William Gibson", "9780441569595", "Science Fiction", "1984-07-01",
            "Ace", "English", "271",
            "Case is a washed-up computer hacker who was once the best in the world. A mysterious employer named Armitage offers to repair his damaged nervous system in return for one more job. Case teams up with the street samurai Molly Millions and enters a dangerous plot involving artificial intelligences. The story moves from the slums of Japan to space stations and the digital world called the matrix. It defined the cyberpunk genre and shaped how we imagine the internet."},
        {"S092", "The Martian", "Andy Weir", "9780553418026", "Science Fiction", "2014-02-11",
            "Broadway Books", "English", "369",
            "Astronaut Mark Watney is left behind on Mars when his crew believes he is dead after a dust storm. He is alone with limited food and no way to contact Earth. Using his botany and engineering skills, he grows potatoes and improvises tools to stay alive. Back on Earth, NASA discovers he has survived and plans a rescue. The novel is a funny and tense story of science, problem solving and determination."},
        {"S093", "And Then There Were None", "Agatha Christie", "9780312330873", "Mystery & Thriller", "1939-11-06",
            "St. Martin's Paperbacks", "English", "272",
            "Ten strangers are invited to an isolated island off the coast of Devon. A recorded voice accuses each of them of a past crime that went unpunished. One by one the guests are killed in a manner that follows an old nursery rhyme. Trapped on the island with no way to leave, the survivors realize that the murderer must be one of them. The book is the best-selling mystery novel of all time."},
        {"S094", "Murder on the Orient Express", "Agatha Christie", "9780062693662", "Mystery & Thriller", "1934-01-01",
            "William Morrow", "English", "256",
            "The famous detective Hercule Poirot boards the luxurious Orient Express train in Istanbul. During the night a heavy snowstorm stops the train and an American businessman is found stabbed in his compartment. Every passenger in the carriage has a reason to lie and a strange connection to the victim. Poirot interviews the suspects and studies the clues one at a time. His solution is one of the most surprising in detective fiction."},
        {"S095", "The Da Vinci Code", "Dan Brown", "9780307474278", "Mystery & Thriller", "2003-03-18",
            "Anchor", "English", "597",
            "Harvard professor Robert Langdon is called to the Louvre in Paris after the curator is found murdered. Near the body are strange codes that lead Langdon and the cryptologist Sophie Neveu to a hidden secret. They follow a trail of symbols in famous works of art and old religious sites. Pursued by the police and a fanatical monk, they race to uncover the truth before it is lost. The novel is a fast-paced thriller that mixes art, history and conspiracy."},
        {"S096", "Gone Girl", "Gillian Flynn", "9780307588371", "Mystery & Thriller", "2012-06-05",
            "Broadway Books", "English", "415",
            "On the morning of their fifth wedding anniversary, Amy Dunne disappears from her home in Missouri. Her husband Nick quickly becomes the main suspect as the media and police dig into their marriage. Chapters alternate between Nick's account and Amy's diary entries. Secrets, lies and hidden resentments come to light as the investigation continues. The novel is a dark and twisting psychological thriller about marriage and image."},
        {"S097", "Dogeaters", "Jessica Hagedorn", "9780140231939", "Filipino Classics", "1990-01-01",
            "Penguin Books", "English", "251",
            "Set in Manila in the 1950s and in the years of martial law, the novel follows a large cast of characters from every level of society. A young girl named Rio Gonzaga grows up in a wealthy family fascinated by movies and radio dramas. Other voices belong to a politician, a pimp, a beauty queen and a revolutionary. Their stories overlap as the country moves toward political violence. Hagedorn paints a vivid, funny and bitter portrait of Philippine culture and power."},
        {"S098", "America Is in the Heart", "Carlos Bulosan", "9780295952895", "Filipino Classics", "1946-01-01",
            "University of Washington Press", "English", "344",
            "Carlos Bulosan describes his childhood in a poor farming village in the Philippines and his later journey to the United States. He arrives in the 1930s and works in canneries and farms up and down the West Coast. Along the way he suffers poverty, racism and violence as part of a community of Filipino migrant workers. Through it all he finds hope in books, in friendships and in the dream of a more just America. The memoir is considered a classic of Filipino American literature."},
        {"S099", "The Subtle Art of Not Giving a F*ck", "Mark Manson", "9780062457714", "Self-Help", "2016-09-13",
            "Harper", "English", "224",
            "Mark Manson argues that chasing constant positivity makes people unhappy. He claims that real satisfaction comes from choosing what to care about and accepting the problems that come with those choices. The book encourages readers to take responsibility, face their limits and accept uncertainty. Manson uses personal stories and examples from history to make his points. He writes with blunt humor and a practical approach to modern life."},
        {"S100", "Educated", "Tara Westover", "9780399590504", "Biography & Memoir", "2018-02-20",
            "Random House", "English", "334",
            "Tara Westover grows up in the mountains of Idaho in a strict survivalist family. She does not go to school and is taught at home to distrust doctors, schools and the government. At seventeen she teaches herself enough to enter Brigham Young University, then goes on to study at Cambridge and Harvard. Education changes the way she sees the world and brings her into painful conflict with her family. The memoir is a powerful account of learning, loyalty and self-invention."},
    };

    private SampleBooks() {
    }

    static void addOnce(AdminController controller) {
        if (!Files.exists(MARKER)) {
            replaceBooks(controller);
        }
        if (!Files.exists(COVERS_MARKER)) {
            downloadCovers(controller);
        }
    }

        private static void replaceBooks(AdminController controller) {
        try {
            for (String[] b : BOOKS) {
                LocalDate released = LocalDate.parse(b[5]);
                Book existing = controller.findBook(b[0]);
                if (existing == null) {
                    int total = MIN_COPIES + RANDOM.nextInt(MAX_COPIES - MIN_COPIES + 1);
                    Result<Void> added = controller.addBook(b[0], b[1], b[2], b[3], b[4], total, released);
                    if (!added.isSuccess()) {
                        System.err.println("Could not add " + b[1] + ": " + added.getMessage());
                        continue;
                    }
                } else {
                    if (!existing.getTitle().equalsIgnoreCase(b[1])) {
                        existing.setCoverPath("");
                    }
                    Result<Void> updated = controller.updateBook(b[0], b[1], b[2], b[3], b[4],
                            existing.getTotalCopies(), released);
                    if (!updated.isSuccess()) {
                        System.err.println("Could not update " + b[1] + ": " + updated.getMessage());
                        continue;
                    }
                }
                controller.setMoreDetails(b[0], b[9], b[6], b[7], b[8]);
            }
            Files.writeString(MARKER, "The book catalogue was loaded.");
        } catch (IOException e) {
            System.err.println("Could not save the catalogue marker: " + e.getMessage());
        }
    }

    private static final Pattern COVER_ID = Pattern.compile("\"cover_i\"\\s*:\\s*(\\d+)");

        private static void downloadCovers(AdminController controller) {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .build();
        if (!internetReachable(client)) {
            System.err.println("No internet connection, covers will be downloaded on the next start.");
            return;
        }
        List<String[]> missing = new ArrayList<>();
        for (String[] b : BOOKS) {
            Book book = controller.findBook(b[0]);
            if (book != null && (book.getCoverPath().isEmpty() || !new File(book.getCoverPath()).isFile())) {
                missing.add(b);
            }
        }
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Future<byte[]>> pictures = new ArrayList<>();
        for (String[] b : missing) {
            pictures.add(pool.submit(() -> findCover(client, b[3], b[1], b[2])));
        }
        int saved = 0;
        for (int i = 0; i < missing.size(); i++) {
            try {
                byte[] data = pictures.get(i).get();
                if (data == null) {
                    continue;
                }
                File temp = File.createTempFile("circa_cover_", ".jpg");
                try {
                    Files.write(temp.toPath(), data);
                    if (controller.setCover(missing.get(i)[0], temp).isSuccess()) {
                        saved++;
                    }
                } finally {
                    temp.delete();
                }
            } catch (Exception e) {
                System.err.println("Cover skipped for " + missing.get(i)[1] + ": " + e.getMessage());
            }
        }
        pool.shutdown();
        System.out.println("Covers downloaded: " + saved + " of " + missing.size());
        try {
            Files.writeString(COVERS_MARKER, "Covers were downloaded. Delete this file to try again.");
        } catch (IOException e) {
            System.err.println("Could not save the cover marker: " + e.getMessage());
        }
    }

    private static boolean internetReachable(HttpClient client) {
        return get(client, "https://openlibrary.org/", 4) != null;
    }

    private static byte[] findCover(HttpClient client, String isbn, String title, String author) {
        byte[] picture = get(client, "https://covers.openlibrary.org/b/isbn/" + isbn + "-L.jpg?default=false", 10);
        if (isPicture(picture)) {
            return picture;
        }
        String search = "https://openlibrary.org/search.json?limit=1&fields=cover_i&title=" + encode(title)
                + "&author=" + encode(author);
        byte[] result = get(client, search, 10);
        if (result != null) {
            Matcher m = COVER_ID.matcher(new String(result, StandardCharsets.UTF_8));
            if (m.find()) {
                picture = get(client, "https://covers.openlibrary.org/b/id/" + m.group(1) + "-L.jpg?default=false", 10);
                if (isPicture(picture)) {
                    return picture;
                }
            }
        }
        return null;
    }

    private static boolean isPicture(byte[] data) {
        return data != null && data.length > 2000;
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    private static byte[] get(HttpClient client, String url, int seconds) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(seconds))
                    .header("User-Agent", "CIRCA-Library/1.0")
                    .GET().build();
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            return response.statusCode() == 200 ? response.body() : null;
        } catch (IOException e) {
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
