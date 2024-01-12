package com.ctidath.nlp;

import com.ctidath.dataContainers.ForumPost;
import opennlp.tools.parser.Parse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

class NLPMethodsTest {


    @Test
    public void testPrintingOfTaggedText(){
        String sentence = "I prefer morning flights over the boring, night ones!";
        ForumPost testPost = new ForumPost(sentence);
        ForumPost testPost2 = new ForumPost("test, -non-gramatically complete sentence");
        ArrayList<ForumPost> postList = new ArrayList<>();
        postList.add(testPost2); postList.add(testPost);
        postList = NLPMethods.tagForumPostList(postList);
        for(ForumPost post: postList) {
            post.taggedText.print();
        }
    }

    @Test
    public void testSentenceParser(){
        String testString = "I prefer morning flights";
        Parse parse = NLPMethods.sentenceConstituencyParser(testString);

        StringBuffer resultString =  new StringBuffer();

        parse.show(resultString);
        System.out.println(resultString);
    }


    @Test
    void testLanguageRecognition(){
        String englishText = "This king made several improvements to the capital during his reign: he completed the " +
                "construction of Paris's first uncovered, sidewalk-lined bridge, the Pont Neuf, built a Louvre " +
                "extension connecting it to the Tuileries Palace, and created the first Paris residential square," +
                " the Place Royale, now Place des Vosges. In spite of Henry IV's efforts to improve city circulation, " +
                "the narrowness of Paris's streets was a contributing factor in his assassination near Les Halles " +
                "marketplace in 1610.";
        String frenchText = " C'est également l'une des principales places financières mondiales. Elle est par ailleurs" +
                " la capitale mondiale du luxe, de la haute couture et de la haute gastronomie. La densité de " +
                "l'habitat, de la population, des activités et des réseaux conduisent néanmoins à certains problèmes" +
                " de déplacements, de pollution atmosphérique, d'approvisionnement de la capitale ou de coût de l'immobilier.";
        Assertions.assertEquals(NLPMethods.getLanguage(englishText), "eng");
        Assertions.assertEquals(NLPMethods.getLanguage(frenchText), "fra");
    }

}
