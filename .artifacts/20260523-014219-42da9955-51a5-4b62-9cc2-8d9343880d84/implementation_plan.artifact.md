# Implementation Plan - Flavor Adjustment and Recommendation

Add a feature allowing users to manually adjust wine flavor dimensions via sliders and receive a recommendation for a similar wine from a new database.

## User Review Required

- **UI Flow**: The proposed flow is `DemoResultActivity` -> `FlavorAdjustmentActivity` -> `RecommendationActivity`. Does this meet the "new interface" requirement?
- **Recommendation Logic**: Using the existing Euclidean distance matching against a new `exploratory_wines.json` database.

## Proposed Changes

### [Data & Assets]

#### [NEW] [exploratory_wines.json](file:///Users/zhengqinyang/Downloads/COMP9003/wine-junction9003-main/app/src/main/assets/exploratory_wines.json)
- Create a new JSON database with a list of wines and their flavor profiles.

#### [WineDbLoader.java](file:///Users/zhengqinyang/Downloads/COMP9003/wine-junction9003-main/app/src/main/java/com/example/a9003_wine_junction/data/WineDbLoader.java)
- Add a generic `fromAssets(Context, String)` method to load any JSON wine database from assets.

---

### [UI Components]

#### [activity_demo_result.xml](file:///Users/zhengqinyang/Downloads/COMP9003/wine-junction9003-main/app/src/main/res/layout/activity_demo_result.xml)
- Add an "Adjust Flavor" button above the "Scan another" button.

#### [DemoResultActivity.java](file:///Users/zhengqinyang/Downloads/COMP9003/wine-junction9003-main/app/src/main/java/com/example/a9003_wine_junction/demo/DemoResultActivity.java)
- Set up click listener for the "Adjust" button to start `FlavorAdjustmentActivity`.

#### [NEW] [activity_flavor_adjustment.xml](file:///Users/zhengqinyang/Downloads/COMP9003/wine-junction9003-main/app/src/main/res/layout/activity_flavor_adjustment.xml)
- Layout with 6 `Slider` components (Fruitiness, Tannin, Acidity, Body, Sweetness, Oak).
- "Adjust" button to trigger matching.

#### [NEW] [FlavorAdjustmentActivity.java](file:///Users/zhengqinyang/Downloads/COMP9003/wine-junction9003-main/app/src/main/java/com/example/a9003_wine_junction/demo/FlavorAdjustmentActivity.java)
- Initialize sliders with current wine's flavor values.
- On "Adjust" click:
    - Load `exploratory_wines.json`.
    - Find the best match using `EuclideanSimilarityCalculator`.
    - Start `RecommendationActivity` with the result.

#### [NEW] [activity_recommendation.xml](file:///Users/zhengqinyang/Downloads/COMP9003/wine-junction9003-main/app/src/main/res/layout/activity_recommendation.xml)
- Display the recommendation result text.
- "Back" button to return to the previous result.

#### [NEW] [RecommendationActivity.java](file:///Users/zhengqinyang/Downloads/COMP9003/wine-junction9003-main/app/src/main/java/com/example/a9003_wine_junction/demo/RecommendationActivity.java)
- Display the name of the recommended wine.

---

### [Configuration]

#### [AndroidManifest.xml](file:///Users/zhengqinyang/Downloads/COMP9003/wine-junction9003-main/app/src/main/AndroidManifest.xml)
- Register `FlavorAdjustmentActivity` and `RecommendationActivity`.

## Verification Plan

### Automated Tests
- N/A (UI focused task, but matching logic uses tested `EuclideanSimilarityCalculator`).

### Manual Verification
1. Open the app and go to the "Wine Result" screen (e.g., via the demo pipeline).
2. Click the new "Adjust" button.
3. Verify the `FlavorAdjustmentActivity` opens with 6 sliders.
4. Adjust the sliders and click "Adjust".
5. Verify `RecommendationActivity` shows a wine name from the new database.
6. Click "Back" and verify it returns to the original "Wine Result" screen.
