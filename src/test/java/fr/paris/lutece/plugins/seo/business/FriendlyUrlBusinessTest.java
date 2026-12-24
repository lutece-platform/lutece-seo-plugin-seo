/*
 * Copyright (c) 2002-2020, City of Paris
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
package fr.paris.lutece.plugins.seo.business;

import fr.paris.lutece.test.LuteceTestCase;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class FriendlyUrlBusinessTest extends LuteceTestCase
{
    private final static int THREADS = 8;
    private final static String FRIENDLYURL1 = "FriendlyUrl1";
    private final static String FRIENDLYURL2 = "FriendlyUrl2";
    private final static String TECHNICALURL1 = "TechnicalUrl1";
    private final static String TECHNICALURL2 = "TechnicalUrl2";
    private final static Timestamp DATECREATION1 = null;
    private final static Timestamp DATECREATION2 = null;
    private final static Timestamp DATEMODIFICATION1 = new Timestamp( 2 );
    private final static Timestamp DATEMODIFICATION2 = new Timestamp( 3 );
    private final static boolean ISCANONICAL1 = true;
    private final static boolean ISCANONICAL2 = false;
    private final static boolean ISSITEMAP1 = true;
    private final static boolean ISSITEMAP2 = false;
    private final static String SITEMAPLASTMOD1 = "SitemapLastmod1";
    private final static String SITEMAPLASTMOD2 = "SitemapLastmod2";

    @Test
    public void testBusiness( )
    {
        // Initialize an object
        FriendlyUrl friendlyUrl = new FriendlyUrl( );
        friendlyUrl.setFriendlyUrl( FRIENDLYURL1 );
        friendlyUrl.setTechnicalUrl( TECHNICALURL1 );
        friendlyUrl.setCanonical( ISCANONICAL1 );
        friendlyUrl.setSitemap( ISSITEMAP1 );
        friendlyUrl.setSitemapLastmod( SITEMAPLASTMOD1 );

        // Create test
        FriendlyUrlHome.create( friendlyUrl );

        FriendlyUrl friendlyUrlStored = FriendlyUrlHome.findByPrimaryKey( friendlyUrl.getId( ) );
        assertEquals( friendlyUrlStored.getId( ), friendlyUrl.getId( ) );
        assertEquals( friendlyUrlStored.getFriendlyUrl( ), friendlyUrl.getFriendlyUrl( ) );
        assertEquals( friendlyUrlStored.getTechnicalUrl( ), friendlyUrl.getTechnicalUrl( ) );
        assertEquals( friendlyUrlStored.isCanonical( ), friendlyUrl.isCanonical( ) );
        assertEquals( friendlyUrlStored.isSitemap( ), friendlyUrl.isSitemap( ) );
        assertEquals( friendlyUrlStored.getSitemapLastmod( ), friendlyUrl.getSitemapLastmod( ) );

        // Update test
        friendlyUrl.setFriendlyUrl( FRIENDLYURL2 );
        friendlyUrl.setTechnicalUrl( TECHNICALURL2 );
        friendlyUrl.setCanonical( ISCANONICAL2 );
        friendlyUrl.setSitemap( ISSITEMAP2 );
        friendlyUrl.setSitemapLastmod( SITEMAPLASTMOD2 );
        FriendlyUrlHome.update( friendlyUrl );
        friendlyUrlStored = FriendlyUrlHome.findByPrimaryKey( friendlyUrl.getId( ) );
        assertEquals( friendlyUrlStored.getId( ), friendlyUrl.getId( ) );
        assertEquals( friendlyUrlStored.getFriendlyUrl( ), friendlyUrl.getFriendlyUrl( ) );
        assertEquals( friendlyUrlStored.getTechnicalUrl( ), friendlyUrl.getTechnicalUrl( ) );
        assertEquals( friendlyUrlStored.isCanonical( ), friendlyUrl.isCanonical( ) );
        assertEquals( friendlyUrlStored.isSitemap( ), friendlyUrl.isSitemap( ) );
        assertEquals( friendlyUrlStored.getSitemapLastmod( ), friendlyUrl.getSitemapLastmod( ) );

        // List test
        FriendlyUrlHome.findAll( );

        // Delete test
        FriendlyUrlHome.remove( friendlyUrl.getId( ) );
        friendlyUrlStored = FriendlyUrlHome.findByPrimaryKey( friendlyUrl.getId( ) );
        assertNull( friendlyUrlStored );
    }

    /**
     * Two successive creations get two different increasing identifiers given by the database, and each friendly URL reads
     * back by its identifier.
     */
    @Test
    public void testGeneratedIdentifiers( )
    {
        FriendlyUrl url1 = FriendlyUrlHome.create( newUrl( FRIENDLYURL1 ) );
        FriendlyUrl url2 = FriendlyUrlHome.create( newUrl( FRIENDLYURL2 ) );

        try
        {
            assertTrue( url2.getId( ) > url1.getId( ) );
            assertEquals( FRIENDLYURL1, FriendlyUrlHome.findByPrimaryKey( url1.getId( ) ).getFriendlyUrl( ) );
            assertEquals( FRIENDLYURL2, FriendlyUrlHome.findByPrimaryKey( url2.getId( ) ).getFriendlyUrl( ) );
        }
        finally
        {
            FriendlyUrlHome.remove( url1.getId( ) );
            FriendlyUrlHome.remove( url2.getId( ) );
        }
    }

    /**
     * Friendly URLs created at the same time by several threads (the generation daemon and the back office) all get distinct
     * identifiers, without error.
     *
     * @throws Exception
     *             if a thread fails
     */
    @Test
    public void testConcurrentCreations( ) throws Exception
    {
        ExecutorService executor = Executors.newFixedThreadPool( THREADS );
        CountDownLatch start = new CountDownLatch( 1 );
        List<Future<Integer>> futures = new ArrayList<>( );
        Set<Integer> setIds = new HashSet<>( );

        try
        {
            for ( int i = 0; i < THREADS; i++ )
            {
                String strFriendlyUrl = "/seo-concurrent-" + i;
                Callable<Integer> task = ( ) -> {
                    start.await( );
                    return FriendlyUrlHome.create( newUrl( strFriendlyUrl ) ).getId( );
                };
                futures.add( executor.submit( task ) );
            }
            start.countDown( );

            for ( Future<Integer> future : futures )
            {
                int nId = future.get( 60, TimeUnit.SECONDS );
                assertTrue( setIds.add( nId ) );
                assertNotNull( FriendlyUrlHome.findByPrimaryKey( nId ) );
            }
        }
        finally
        {
            executor.shutdownNow( );
            setIds.forEach( FriendlyUrlHome::remove );
        }
    }

    private static FriendlyUrl newUrl( String strFriendlyUrl )
    {
        FriendlyUrl url = new FriendlyUrl( );
        url.setFriendlyUrl( strFriendlyUrl );
        url.setTechnicalUrl( TECHNICALURL1 );

        return url;
    }
}
