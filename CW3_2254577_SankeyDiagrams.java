import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.text.Text;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public class CW3_2254577_SankeyDiagrams extends Application {
    static Stage openWindow, diagramWindow;
    private TextField inputPath;

    public static void main(String[] args) {
        launch(args);
    }

    // Create scene
    @Override
    public void start(Stage primaryStage) {
        //create an window to open the file
        this.openWindow = primaryStage;
        Button OKButton = new Button("OK");
        Text textFile = new Text("Please input the path of the file");
        this.inputPath = new TextField();
        Button browserButton = new Button("Browser");
        textFile.setFont(Font.font("Courier", FontPosture.ITALIC, 15));

        HBox hBox = new HBox(10, inputPath, browserButton);
        VBox vBox = new VBox(10, textFile, hBox, OKButton);
        hBox.setHgrow(browserButton, Priority.ALWAYS);
        hBox.setHgrow(inputPath, Priority.ALWAYS);

        Scene openScene = new Scene(vBox, 400, 120);
        openWindow.setResizable(false);
        openWindow.setTitle("CW3_2254577_Input Path");
        openWindow.setScene(openScene);
        openWindow.show();
        //function of Browser button
        browserButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            File selectedFile = fileChooser.showOpenDialog(openWindow);
            if (selectedFile != null) {
                String path = selectedFile.getAbsolutePath();
                inputPath.setText(path);
            }
        });
        //function of OKButton
        OKButton.setOnAction(e -> {
            String path = inputPath.getText();
            //create an error scene
            Map<String, Double> category = null;
            Map<String, Double> label = null;
            String title = "";
            try {
                CW3_2254577_DataFile file1 = new CW3_2254577_DataFile(path);
                category = new HashMap<>(file1.Category());
                label = new HashMap<>(file1.Label());
                title = file1.Title();
            } catch (Exception i) {
                //show error alert if unable to process file
                Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to process input file!\n" + i.getMessage(), ButtonType.OK);
                alert.showAndWait();
                try {
                    stop();
                    inputPath.clear();
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
            //create Diagram Stage
            this.diagramWindow = new Stage();
            SankeyPane pane = new SankeyPane();
            pane.setUserData(new SankeyPaneData(category, label, title));
            Scene diagramScene = new Scene(pane, 800, 500);
            diagramWindow.setMinWidth(700);
            diagramWindow.setMinHeight(500);
            diagramWindow.setTitle("CW3_2254577_SankeyDiagrams");
            diagramWindow.setScene(diagramScene);
            inputPath.clear();
            switchStage(diagramWindow, openWindow);
        });
    }

    private void switchStage(Stage showStage, Stage hideStage) {
        if (showStage.isShowing()) {
            showStage.toFront();
        } else {
            showStage.show();
        }
        hideStage.hide();
    }
}

//Get data
class SankeyPaneData {
    public Map<String, Double> category;
    public Map<String, Double> label;
    public String title;

    SankeyPaneData(Map<String, Double> category, Map<String, Double> label, String title) {
        this.category = category;
        this.label = label;
        this.title = title;
    }
}

class SankeyPane extends Pane {
    private void paint() {
        getChildren().clear();
        SankeyPaneData data = (SankeyPaneData) getUserData();
        int num = data.category.keySet().size(); //number of the branch rectangles
        double totalHeight = getHeight() / 10 * 8;
        double mulHeight = 0; //The number of times the height of the rectangle is enlarged or reduced
        String label = "";
        double labelHeight = 0;
        double recWidth = getWidth() / 80;
        double recHeight = 0;
        double startWidth = getWidth() / 4 - recWidth;
        double startHeight = 0;
        double endWidth = getWidth() * 3 / 4 - getWidth() / 8;
        double endHeight = 0;
        int count = 1;
        Color labelRecColor = Color.rgb(0, 128, 255, 0.8);

        //Create the main rectangle
        for (String s : data.label.keySet()) {
            label = s;
            labelHeight = data.label.get(s); //the value of main item
            mulHeight = labelHeight / (getHeight() * 2 / 5);
            recHeight = (totalHeight - labelHeight / mulHeight) / num - 1;
            startHeight = getHeight() / 2 - labelHeight / mulHeight / 2;
            endHeight = getHeight() / 2 - (labelHeight / mulHeight + recHeight * (num - 1)) / 2;
            Rectangle labelRectangle = new Rectangle(startWidth, startHeight, recWidth * 2, labelHeight / mulHeight);
            labelRectangle.setFill(labelRecColor);
            labelRectangle.setStroke(labelRecColor);
            getChildren().add(labelRectangle);
        }
        //Create the branch rectangles
        double tempHeight = endHeight;
        for (String s : data.category.keySet()) {
            Rectangle categoryRectangle = new Rectangle(endWidth, tempHeight, recWidth * 2, data.category.get(s) / mulHeight);
            Text categoryText = new Text(endWidth + recWidth + (endWidth - startWidth) * 0.05, tempHeight + data.category.get(s) / mulHeight / 2 + 5, s + ": " + data.category.get(s));
            double heightR = data.category.get(s) / mulHeight + recHeight;
            tempHeight += heightR; //the beginning height of each branch rectangle
            double hue = (double) count / num * 360;
            Color catRecColor = Color.hsb(hue, 0.5, 0.8);
            categoryRectangle.setStroke(catRecColor);
            categoryRectangle.setFill(catRecColor);
            count++;
            categoryText.setFont(Font.font("Courier", FontPosture.ITALIC, 15));
            getChildren().add(categoryRectangle);
            getChildren().add(categoryText);
        }
        //Create curve between the main rectangle and branch rectangles
        double startPathHeight = startHeight;
        double endCurveHeight = endHeight;
        double throughCurveWidth1 = startWidth + getWidth() / 8 + recWidth * 2; //the first way point of the Bézier curve
        double throughCurveWidth2 = endWidth - getWidth() / 8; //the second way point of the Bézier curve
        count = 1;
        for (String s : data.category.keySet()) {
            double catRecHeight = data.category.get(s) / mulHeight; //the height of each branch rectangle
            Path path = new Path();
            //begin point
            MoveTo moveTo = new MoveTo(startWidth + recWidth * 2, startPathHeight);
            //upper curve
            CubicCurveTo curve1 = new CubicCurveTo(throughCurveWidth1, startPathHeight, throughCurveWidth2, endCurveHeight, endWidth, endCurveHeight);
            //line on the branch rectangle
            LineTo lineTo1 = new LineTo(endWidth, endCurveHeight + catRecHeight);
            //lower curve
            CubicCurveTo curve2 = new CubicCurveTo(throughCurveWidth2, endCurveHeight + catRecHeight, throughCurveWidth1, startPathHeight + catRecHeight, startWidth + recWidth * 2, startPathHeight + catRecHeight);
            //line on the main rectangle
            LineTo lineTo2 = new LineTo(startWidth + recWidth * 2, startHeight);
            endCurveHeight = endCurveHeight + catRecHeight + recHeight; //the beginning height of the lower Bézier curve and the end height of the upper Bézier curve
            startPathHeight += catRecHeight; //the beginning height of the upper Bézier curve and the end height of the lower Bézier curve
            //add to the path
            path.getElements().add(moveTo);
            path.getElements().add(curve1);
            path.getElements().add(lineTo1);
            path.getElements().add(curve2);
            path.getElements().add(lineTo2);
            //filled colors
            double hue = (double) count / num * 360;
            LinearGradient linearGradient = new LinearGradient(
                    0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0.0, labelRecColor),
                    new Stop(1.0, Color.hsb(hue, 0.5, 0.8))
            );
            count++;
            path.setFill(linearGradient);
            path.setStroke(linearGradient);
            path.setOpacity(0.7);
            getChildren().add(path);
        }
        //text of the main rectangle
        Text labelText = new Text(getWidth() / 4 + (endWidth - startWidth) * 0.05, getHeight() / 2 - 10, label + ": " + labelHeight);
        Text titleText = new Text(getWidth() / 7, getHeight() / 6, data.title);
        labelText.setFont(Font.font("Courier", FontPosture.ITALIC, 15));
        titleText.setFont(Font.font("Courier", FontWeight.BOLD, FontPosture.ITALIC, 20));
        getChildren().add(labelText);
        getChildren().add(titleText);

        //set go back button
        Button backButton = new Button("Back");
        backButton.setTranslateX(getWidth() * 80 / 100);
        backButton.setTranslateY(getHeight() * 90 / 100);
        backButton.setOnAction(e -> {
            CW3_2254577_SankeyDiagrams.openWindow.show();
            CW3_2254577_SankeyDiagrams.openWindow.toFront();
        });
        getChildren().add(backButton);
    }

    @Override
    public void setWidth(double width) {
        super.setWidth(width);
        paint();
    }

    @Override
    public void setHeight(double height) {
        super.setHeight(height);
        paint();
    }
}