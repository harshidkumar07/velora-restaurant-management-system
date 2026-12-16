-- MySQL dump 10.13  Distrib 26.10.0, for macos15 (arm64)
--
-- Host: localhost    Database: velora_db
-- ------------------------------------------------------
-- Server version	26.10.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Dumping data for table `menu_category`
--

LOCK TABLES `menu_category` WRITE;
/*!40000 ALTER TABLE `menu_category` DISABLE KEYS */;
INSERT INTO `menu_category` (`id`, `active`, `description`, `name`) VALUES (4,0x01,'Elegant beginnings, crafted to awaken the palate.','Starters');
INSERT INTO `menu_category` (`id`, `active`, `description`, `name`) VALUES (5,0x01,'Fresh ingredients and comforting flavours in every bowl.','Soups & Salads');
INSERT INTO `menu_category` (`id`, `active`, `description`, `name`) VALUES (6,0x01,'Signature creations inspired by cuisines from around the world.','Main Course');
INSERT INTO `menu_category` (`id`, `active`, `description`, `name`) VALUES (7,0x01,'A sweet finale to an unforgettable dining experience.','Desserts');
INSERT INTO `menu_category` (`id`, `active`, `description`, `name`) VALUES (8,0x01,'Refreshing handcrafted drinks, coffee and more.','Beverages');
/*!40000 ALTER TABLE `menu_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `menu_item`
--

LOCK TABLES `menu_item` WRITE;
/*!40000 ALTER TABLE `menu_item` DISABLE KEYS */;
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (3,0x01,'Charcoal-grilled paneer served with saffron yoghurt, mint chutney and pickled onions.','http://127.0.0.1:5500/frontend/images/menu/01-tandoor-reverie.jpg','Tandoor Reverie',475.00,4);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (4,0x01,'Crispy lotus stem tossed in a honey-chilli glaze, finished with sesame and spring onions.','http://127.0.0.1:5500/frontend/images/menu/02-lotus-ember.jpg','Lotus Ember',425.00,4);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (5,0x01,'Toasted sourdough topped with fresh tomatoes, basil, olive oil and parmesan.','http://127.0.0.1:5500/frontend/images/menu/03-tomato-basil-bruschetta.jpg','Tomato Basil Bruschetta',395.00,4);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (6,0x01,'Crispy chicken bites coated in a Korean-inspired glaze, served with sesame and pickled vegetables.','http://127.0.0.1:5500/frontend/images/menu/04-seoul-glazed-chicken.jpg','Seoul Glazed Chicken',625.00,4);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (7,0x01,'Slow-roasted tomatoes blended with fresh basil and cream, served with herb croutons.','http://127.0.0.1:5500/frontend/images/menu/05-roasted-tomato-veloute.jpg','Roasted Tomato Velouté',325.00,5);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (8,0x01,'Creamy coconut milk, lemongrass, mushrooms, lime and aromatic herbs.','http://127.0.0.1:5500/frontend/images/menu/06-thai-coconut-soup.jpg','Thai Coconut Soup',345.00,5);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (9,0x01,'Seasonal greens, cherry tomatoes, olives and feta tossed in a refreshing citrus dressing.','http://127.0.0.1:5500/frontend/images/menu/07-mediterranean-garden-salad.jpg','Mediterranean Garden Salad',425.00,5);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (10,0x01,'Soft paneer in a rich tomato-cashew gravy, served with butter naan.','http://127.0.0.1:5500/frontend/images/menu/08-royal-paneer-makhani.jpg','Royal Paneer Makhani',695.00,6);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (11,0x01,'Slow-cooked black lentils enriched with butter, cream and traditional Indian spices.','http://127.0.0.1:5500/frontend/images/menu/09-dal-makhani-royale.jpg','Dal Makhani Royale',595.00,6);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (12,0x01,'Creamy Arborio rice prepared with wild mushrooms, parmesan and a touch of truffle oil.','http://127.0.0.1:5500/frontend/images/menu/10-wild-mushroom-risotto.jpg','Wild Mushroom Risotto',795.00,6);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (13,0x01,'Penne pasta tossed in a creamy tomato sauce with parmesan and fresh herbs.','http://127.0.0.1:5500/frontend/images/menu/11-rose-toscana.jpg','Rosé Toscana',675.00,6);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (14,0x01,'Wok-tossed noodles with seasonal vegetables and a savoury Asian-inspired sauce.','http://127.0.0.1:5500/frontend/images/menu/12-tokyo-wok-noodles.jpg','Tokyo Wok Noodles',625.00,6);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (15,0x01,'Grilled seasonal vegetables served with mashed potatoes and creamy pepper sauce.','http://127.0.0.1:5500/frontend/images/menu/13-garden-vegetable-steak.jpg','Garden Vegetable Steak',725.00,6);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (16,0x01,'Tender grilled chicken accompanied by buttery mashed potatoes, seasonal greens and pepper jus.','http://127.0.0.1:5500/frontend/images/menu/14-herb-grilled-chicken.jpg','Herb-Grilled Chicken',895.00,6);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (17,0x01,'Fragrant basmati rice layered with slow-cooked chicken, saffron and traditional dum spices.','http://127.0.0.1:5500/frontend/images/menu/15-saffron-chicken-biryani.jpg','Saffron Chicken Biryani',825.00,6);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (18,0x01,'Warm dark chocolate cake with a molten centre, served with vanilla ice cream.','http://127.0.0.1:5500/frontend/images/menu/16-midnight-fondant.jpg','Midnight Fondant',425.00,7);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (19,0x01,'Traditional pistachio ice-cream delicately flavoured with saffron, cardamom and toasted nuts.','http://127.0.0.1:5500/frontend/images/menu/17-pistachio-ice-cream.jpg','Pistachio Ice-Cream',375.00,7);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (20,0x01,'Espresso-soaked sponge layered with mascarpone cream and finished with cocoa.','http://127.0.0.1:5500/frontend/images/menu/18-velvet-tiramisu.jpg','Velvet Tiramisu',425.00,7);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (21,0x01,'Silky mango cheesecake with a crisp biscuit base and fresh mango compote','http://127.0.0.1:5500/frontend/images/menu/19-golden-orchard.jpg','Golden Orchard',395.00,7);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (22,0x01,'A refreshing blend of blueberry, lavender and lemon.','http://127.0.0.1:5500/frontend/images/menu/20-blue-velvet.jpg','Blue Velvet',345.00,8);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (23,0x01,'Fresh watermelon blended with mint and lime.','http://127.0.0.1:5500/frontend/images/menu/21-crimson-breeze.jpg','Crimson Breeze',295.00,8);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (24,0x01,'A vibrant mix of passion fruit, lime and sparkling soda.','http://127.0.0.1:5500/frontend/images/menu/22-golden-hour.jpg','Golden Hour',325.00,8);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (25,0x01,'Fresh mint leaves, zesty lime and sparkling soda.','http://127.0.0.1:5500/frontend/images/menu/23-classic-virgin-mojito.jpg','Classic Virgin Mojito',275.00,8);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (26,0x01,'Rich espresso blended with chilled milk and condensed milk.','http://127.0.0.1:5500/frontend/images/menu/24-iced-spanish-latte.jpg','Iced Spanish Latte',295.00,8);
INSERT INTO `menu_item` (`id`, `available`, `description`, `image_url`, `name`, `price`, `category_id`) VALUES (27,0x01,'Japanese matcha blended with chilled milk for a smooth, refreshing finish.','http://127.0.0.1:5500/frontend/images/menu/25-kyoto-matcha.jpg','Kyoto Matcha',345.00,8);
/*!40000 ALTER TABLE `menu_item` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-16 15:42:55
