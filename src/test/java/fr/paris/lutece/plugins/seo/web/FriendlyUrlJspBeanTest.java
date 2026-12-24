/*
 * Copyright (c) 2002-2019, Mairie de Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.seo.web;

import fr.paris.lutece.plugins.seo.business.FriendlyUrl;
import fr.paris.lutece.plugins.seo.business.FriendlyUrlHome;
import fr.paris.lutece.plugins.seo.service.SEODataKeys;
import fr.paris.lutece.portal.business.template.CommonsInclude;
import fr.paris.lutece.portal.service.admin.AccessDeniedException;
import fr.paris.lutece.portal.service.datastore.DatastoreService;
import fr.paris.lutece.portal.service.security.SecurityTokenService;
import fr.paris.lutece.portal.service.template.CommonsService;
import fr.paris.lutece.test.LuteceTestCase;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import fr.paris.lutece.test.mocks.MockHttpServletRequest;

/**
 *
 * @author levy
 */
public class FriendlyUrlJspBeanTest extends LuteceTestCase
{
    private static final String DATA_FROM = "http://friendly.url/";
    private static final String DATA_TO = "http://technical.url/";
    private static final String DATA_CANONICAL = "1";
    private static final String DATA_SITEMAP = "1";
    private static final String DATA_CHANGE_FREQ = "weekly";
    private static final String DATA_PRIORITY = "0.5";

    private static final String [ ] TOGGLES = {
            FriendlyUrlJspBean.TOGGLE_CANONICAL_URLS, FriendlyUrlJspBean.TOGGLE_FRIENDLY_URL_DAEMON, FriendlyUrlJspBean.TOGGLE_REPLACE_URL
    };

    @Test
    public void testSEO( )
    {
        for ( CommonsInclude ci : CommonsService.getCommonsIncludes( ) )
        {
            CommonsService.activateCommons( ci.getKey( ) );
            System.out.println( "############################ Tests using " + ci.getName( ) + " " + ci.getDescription( ) );

            doDeleteAllUrls( );
            getCreateUrl( );
            doCreateUrl( );
            // the table was emptied before: the only URL is the one just created, its id is given by the database
            assertEquals( 1, FriendlyUrlHome.findAll( ).size( ) );
            String strUrlId = String.valueOf( FriendlyUrlHome.findAll( ).get( 0 ).getId( ) );
            getManageFriendlyUrls( );
            getModifyUrl( strUrlId );
            doModifyUrl( strUrlId );
            deleteUrl( );
            doDeleteUrl( strUrlId );
        }
    }

    /**
     * Test of getManageFriendlyUrls method, of class FriendlyUrlJspBean.
     */
    private void getManageFriendlyUrls( )
    {
        System.out.println( "getManageFriendlyUrls" );
        HttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        instance.getManageFriendlyUrls( request );
    }

    /**
     * Test of getCreateUrl method, of class FriendlyUrlJspBean.
     */
    private void getCreateUrl( )
    {
        System.out.println( "getCreateUrl" );
        HttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        instance.getCreateUrl( request );
    }

    /**
     * Test of doCreateUrl method, of class FriendlyUrlJspBean.
     */
    private void doCreateUrl( )
    {
        System.out.println( "doCreateUrl" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_FROM, DATA_FROM );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_TO, DATA_TO );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_CANONICAL, DATA_CANONICAL );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_SITEMAP, DATA_SITEMAP );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_CHANGE_FREQ, DATA_CHANGE_FREQ );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_PRIORITY, DATA_PRIORITY );

        request.setParameter( SecurityTokenService.PARAMETER_TOKEN,
                SecurityTokenService.getInstance( ).getToken( request, FriendlyUrlJspBean.ACTION_CREATE_URL ) );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        try
        {
            instance.doCreateUrl( request );
        }
        catch( AccessDeniedException e )
        {
            fail( "a valid token must be accepted" );
        }
    }

    /**
     * Test of getModifyUrl method, of class FriendlyUrlJspBean.
     */
    private void getModifyUrl( String strUrlId )
    {
        System.out.println( "getModifyUrl" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_URL_ID, strUrlId );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        instance.getModifyUrl( request );
    }

    /**
     * Test of doModifyUrl method, of class FriendlyUrlJspBean.
     */
    private void doModifyUrl( String strUrlId )
    {
        System.out.println( "doModifyUrl" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_URL_ID, strUrlId );
        request.setParameter( SecurityTokenService.PARAMETER_TOKEN,
                SecurityTokenService.getInstance( ).getToken( request, FriendlyUrlJspBean.ACTION_MODIFY_URL ) );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        try
        {
            instance.doModifyUrl( request );
        }
        catch( AccessDeniedException e )
        {
            fail( "a valid token must be accepted" );
        }
    }

    /**
     * Test of deleteUrl method, of class FriendlyUrlJspBean.
     */
    private void deleteUrl( )
    {
        System.out.println( "deleteUrl" );
        HttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        instance.deleteUrl( request );
    }

    /**
     * Test of doDeleteUrl method, of class FriendlyUrlJspBean.
     */
    private void doDeleteUrl( String strUrlId )
    {
        System.out.println( "doDeleteUrl" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_URL_ID, strUrlId );
        request.setParameter( SecurityTokenService.PARAMETER_TOKEN,
                SecurityTokenService.getInstance( ).getToken( request, FriendlyUrlJspBean.ACTION_DELETE_URL ) );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        try
        {
            instance.doDeleteUrl( request );
        }
        catch( AccessDeniedException e )
        {
            fail( "a valid token must be accepted" );
        }
    }

    /**
     * Test of doDeleteAllUrls method, of class FriendlyUrlJspBean.
     */

    private void doDeleteAllUrls( )
    {
        System.out.println( "doDeleteAllUrls" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( SecurityTokenService.PARAMETER_TOKEN,
                SecurityTokenService.getInstance( ).getToken( request, FriendlyUrlJspBean.ACTION_DELETE_ALL_URLS ) );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        try
        {
            instance.doDeleteAllUrls( request );
        }
        catch( AccessDeniedException e )
        {
            fail( "a valid token must be accepted" );
        }
    }

    /**
     * Creating a url requires the token of the creation form.
     */
    @Test
    public void testDoCreateUrlWithoutToken( )
    {
        int nCount = FriendlyUrlHome.findAll( ).size( );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_FROM, "/created-without-token" );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_TO, DATA_TO );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertThrows( AccessDeniedException.class, ( ) -> instance.doCreateUrl( request ) );
        assertEquals( nCount, FriendlyUrlHome.findAll( ).size( ) );
    }

    /**
     * Modifying a url requires the token of the modification form.
     */
    @Test
    public void testDoModifyUrlWithoutToken( )
    {
        FriendlyUrl friendlyUrl = new FriendlyUrl( );
        friendlyUrl.setFriendlyUrl( "/unchanged" );
        friendlyUrl.setTechnicalUrl( "/jsp/site/Portal.jsp?page_id=2" );
        FriendlyUrlHome.create( friendlyUrl );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_URL_ID, String.valueOf( friendlyUrl.getId( ) ) );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_FROM, "/changed" );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_TO, DATA_TO );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertThrows( AccessDeniedException.class, ( ) -> instance.doModifyUrl( request ) );
        assertEquals( "/unchanged", FriendlyUrlHome.findByPrimaryKey( friendlyUrl.getId( ) ).getFriendlyUrl( ) );
        FriendlyUrlHome.remove( friendlyUrl.getId( ) );
    }

    /**
     * The creation and modification forms carry a token.
     */
    @Test
    public void testFormsCarryToken( )
    {
        FriendlyUrl friendlyUrl = new FriendlyUrl( );
        friendlyUrl.setFriendlyUrl( "/form" );
        friendlyUrl.setTechnicalUrl( "/jsp/site/Portal.jsp?page_id=2" );
        FriendlyUrlHome.create( friendlyUrl );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_URL_ID, String.valueOf( friendlyUrl.getId( ) ) );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertTrue( instance.getCreateUrl( request ).contains( "name=\"token\"" ), "create form" );
        assertTrue( instance.getModifyUrl( request ).contains( "name=\"token\"" ), "modify form" );
        FriendlyUrlHome.remove( friendlyUrl.getId( ) );
    }

    /**
     * Generating the rule file requires the token of the dashboard form.
     */
    @Test
    public void testDoGenerateWithoutToken( )
    {
        DatastoreService.setDataValue( SEODataKeys.KEY_CONFIG_UPTODATE, "unchanged" );
        HttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertThrows( AccessDeniedException.class, ( ) -> instance.doGenerate( request ) );
        assertEquals( "unchanged", DatastoreService.getDataValue( SEODataKeys.KEY_CONFIG_UPTODATE, "" ) );
    }

    /**
     * Generating the friendly urls requires the token of the generation form.
     */
    @Test
    public void testDoGenerateAliasRulesWithoutToken( )
    {
        DatastoreService.setDataValue( SEODataKeys.KEY_GENERATOR_ADD_PATH, "unchanged" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( "option_add_path", "on" );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertThrows( AccessDeniedException.class, ( ) -> instance.doGenerateAliasRules( request ) );
        assertEquals( "unchanged", DatastoreService.getDataValue( SEODataKeys.KEY_GENERATOR_ADD_PATH, "" ) );
    }

    /**
     * Toggling an option requires the token of the dashboard form.
     */
    @Test
    public void testDoToggleWithoutToken( )
    {
        DatastoreService.setDataValue( SEODataKeys.KEY_CANONICAL_URLS_ENABLED, DatastoreService.VALUE_FALSE );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_TOGGLE, FriendlyUrlJspBean.TOGGLE_CANONICAL_URLS );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertThrows( AccessDeniedException.class, ( ) -> instance.doToggle( request ) );
        assertEquals( DatastoreService.VALUE_FALSE, DatastoreService.getDataValue( SEODataKeys.KEY_CANONICAL_URLS_ENABLED, "" ) );
    }

    /**
     * Updating the settings of a generator requires the token of the generation page.
     */
    @Test
    public void testDoUpdateGeneratorSettingsWithoutToken( )
    {
        String strKey = SEODataKeys.PREFIX_GENERATOR + "test" + SEODataKeys.SUFFIX_CHANGE_FREQ;
        DatastoreService.setDataValue( strKey, "unchanged" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( "generator_key", "test" );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_CHANGE_FREQ, "daily" );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_PRIORITY, "0.5" );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertThrows( AccessDeniedException.class, ( ) -> instance.doUpdateGeneratorSettings( request ) );
        assertEquals( "unchanged", DatastoreService.getDataValue( strKey, "" ) );
    }

    /**
     * The forms of the generation page carry a security token.
     */
    @Test
    public void testGenerateAliasRulesFormsCarryToken( )
    {
        HttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        SEOJspBeanTest.assertFormsCarryToken( instance.getGenerateAliasRules( request ) );
    }

    /**
     * Deleting one url requires the token given with the confirmation.
     */
    @Test
    public void testDoDeleteUrlWithoutToken( )
    {
        FriendlyUrl friendlyUrl = new FriendlyUrl( );
        friendlyUrl.setFriendlyUrl( "/kept" );
        friendlyUrl.setTechnicalUrl( "/jsp/site/Portal.jsp?page_id=2" );
        FriendlyUrlHome.create( friendlyUrl );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.setParameter( FriendlyUrlJspBean.PARAMETER_URL_ID, String.valueOf( friendlyUrl.getId( ) ) );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertThrows( AccessDeniedException.class, ( ) -> instance.doDeleteUrl( request ) );
        assertNotNull( FriendlyUrlHome.findByPrimaryKey( friendlyUrl.getId( ) ) );
        FriendlyUrlHome.remove( friendlyUrl.getId( ) );
    }

    /**
     * Deleting all the urls requires the token given with the confirmation.
     */
    @Test
    public void testDoDeleteAllUrlsWithoutToken( )
    {
        HttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertThrows( AccessDeniedException.class, ( ) -> instance.doDeleteAllUrls( request ) );
    }

    /**
     * The confirmation of the deletion of all the urls carries a token.
     */
    @Test
    public void testDeleteAllUrls( )
    {
        HttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );

        assertNotNull( instance.deleteAllUrls( request ) );
    }

    /**
     * Test of doGenerate method, of class FriendlyUrlJspBean.
     */
    @Test
    public void testDoGenerate( )
    {
        System.out.println( "doGenerate" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        request.setParameter( SecurityTokenService.PARAMETER_TOKEN, SecurityTokenService.getInstance( ).getToken( request, FriendlyUrlJspBean.ACTION_GENERATE_RULE_FILE ) );
        try
        {
            instance.doGenerate( request );
        }
        catch( AccessDeniedException e )
        {
            fail( "a valid token must be accepted" );
        }
    }

    /**
     * Test of getGenerateAliasRules method, of class FriendlyUrlJspBean.
     */
    @Test
    public void testGetGenerateAliasRules( )
    {
        System.out.println( "getGenerateAliasRules" );
        HttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        instance.getGenerateAliasRules( request );
    }

    /**
     * Test of doGenerateAliasRules method, of class FriendlyUrlJspBean.
     */
    @Test
    public void testDoGenerateAliasRules( )
    {
        System.out.println( "doGenerateAliasRules" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        request.setParameter( SecurityTokenService.PARAMETER_TOKEN, SecurityTokenService.getInstance( ).getToken( request, FriendlyUrlJspBean.ACTION_GENERATE_ALIAS_RULES ) );
        try
        {
            instance.doGenerateAliasRules( request );
        }
        catch( AccessDeniedException e )
        {
            fail( "a valid token must be accepted" );
        }
    }

    /**
     * Test of doToggle method, of class FriendlyUrlJspBean.
     */
    @Test
    public void testDoToggle( )
    {
        System.out.println( "doToggle" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        for ( String strToggle : TOGGLES )
        {
            request.setParameter( FriendlyUrlJspBean.PARAMETER_TOGGLE, strToggle );
            request.setParameter( SecurityTokenService.PARAMETER_TOKEN, SecurityTokenService.getInstance( ).getToken( request, FriendlyUrlJspBean.ACTION_TOGGLE ) );
            try
            {
                instance.doToggle( request );
            }
            catch( AccessDeniedException e )
            {
                fail( "a valid token must be accepted" );
            }
        }
    }

    /**
     * Test of doUpdateGeneratorSettings method, of class FriendlyUrlJspBean.
     */
    @Test
    public void testDoUpdateGeneratorSettings( )
    {
        System.out.println( "doUpdateGeneratorSettings" );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        request.setParameter( SecurityTokenService.PARAMETER_TOKEN, SecurityTokenService.getInstance( ).getToken( request, FriendlyUrlJspBean.ACTION_UPDATE_GENERATOR_SETTINGS ) );
        try
        {
            instance.doUpdateGeneratorSettings( request );
        }
        catch( AccessDeniedException e )
        {
            fail( "a valid token must be accepted" );
        }
    }

    /**
     * Test of getPanelTitle method, of class FriendlyUrlJspBean.
     */
    @Test
    public void testGetPanelTitle( )
    {
        System.out.println( "getPanelTitle" );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        instance.getPanelTitle( );
    }

    /**
     * Test of getPanelContent method, of class FriendlyUrlJspBean.
     */
    @Test
    public void testGetPanelContent( )
    {
        System.out.println( "getPanelContent" );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        instance.getPanelContent( );
    }

    /**
     * Test of getPanelOrder method, of class FriendlyUrlJspBean.
     */
    @Test
    public void testGetPanelOrder( )
    {
        System.out.println( "getPanelOrder" );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        instance.getPanelOrder( );
    }

    /**
     * Test of getPanelKey method, of class FriendlyUrlJspBean.
     */
    @Test
    public void testGetPanelKey( )
    {
        System.out.println( "getPanelKey" );
        FriendlyUrlJspBean instance = CDI.current( ).select( FriendlyUrlJspBean.class ).get( );
        instance.getPanelKey( );
    }

}
