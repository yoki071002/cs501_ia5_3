### Explore Boston

an app with 4+ destinations that mimic a 'tour' of a city. Users should be able to navigate deeper into screens and back out while maintaining correct stack behavior.

Requirements:
- Start with Home screen (Intro)
- Categories screen (e.g., Museums, Parks, Restaurants)
- List screen (e.g., “All Museums”)
- Detail screen (e.g., “MIT Museum”)
- Use arguments to pass the selected category and location ID down the navigation path
- Implement stack management such that going 'Home' clears the stack (popUpTo with inclusive = true)
- Use both String and Int arguments in route declarations (NavType.IntType)
- Clearly demonstrate use of NavController.navigate() with structured route strings
- Use rememberNavController() properly and keep navigation logic clean in a separate NavGraph file
- Add a reusable TopAppBar or BottomBar across all screens; Implement logic that disables back button after reaching Home via a full navigation cycle

Documentation:

In this project, I use AI specifically for the reusable TopAppBar where the back arrow icon is involved in.
It uses  `navController.popBackStack()` to navigate back correctly through the stack, and the icon is hidden on the Home screen, which I accidentally ignored initially.
