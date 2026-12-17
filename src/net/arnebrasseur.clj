(ns net.arnebrasseur
  (:require
   [babashka.http-server :as bb-server]
   [clj-yaml.core :as yaml]
   [clojure.java.io :as io]
   [clojure.string :as str]
   [clojure.walk :as walk]
   [lambdaisland.hiccup :as hiccup]
   [lambdaisland.kramdown :as kramdown]
   [lambdaisland.ornament :as o]
   [net.cgrand.enlive-html :as enlive]
   [org.httpkit.server :as server])
  (:import
   (java.io StringReader)
   (java.time LocalDateTime ZoneId)
   (java.time.format DateTimeFormatter)))

(require 'net.arnebrasseur.styles)

(def site-origin "https://arnebrasseur.net")

(defn iso-date [^java.util.Date jud]
  (subs (str (.toInstant jud)) 0 10))

(defn iso-date [^java.util.Date jud]
  (subs (str (.toInstant jud)) 0 10))

(defn rfc-1123-date [^java.util.Date jud]
  (.format (LocalDateTime/ofInstant (.toInstant jud) (ZoneId/systemDefault))
           #_DateTimeFormatter/RFC_1123_DATE_TIME
           (DateTimeFormatter/ofPattern "EEE, d MMM yyyy")))

(defn xml->hiccup [node]
  (cond
    (string? node)
    node

    (seq? node)
    (into [:<>] (map xml->hiccup node))

    (map? node)
    (when-not (= :comment (:type node))
      (into (cond-> [(:tag node)]
              (:attrs node)
              (conj (:attrs node)))
            (map xml->hiccup (:content node))))))

(defn parse-markdown [contents]
  (-> contents
      kramdown/parse-gfm
      StringReader.
      enlive/html-resource
      (enlive/select [:body])
      first
      :content
      xml->hiccup))

(defn slurp-md-with-preamble [file root]
  (let [text     (slurp file)
        preamble (re-find #"^---\n[\s\S]*?\n---\n" text)]
    (if-not preamble
      (println "WARN: no valid preamble in" (str file))
      (let [parsed (yaml/parse-string (str/replace preamble "---\n" ""))
            md     (subs text (count preamble))
            file   (str file)]
        (update
         (merge
          {:md      md
           :content (parse-markdown md)
           :slug    (or (:slug parsed)
                        (-> file
                            (subs (inc (count root)) (count file))
                            (str/replace #".md$" "")))}
          parsed)
         :date
         (fn [d]
           (if (string? d)
             (clojure.instant/read-instant-date d)
             d)))))))

(def language-filters
  {"inline-html"
   (fn [[_ o]]
     (into [::hiccup/unsafe-html] (drop 2 o)))
   "piglet-interactive"
   (fn [[_ o]]
     (into [:piglet-interactive-snippet] (drop 2 o)))
   "python"
   (fn [[_ o]]
     [:pre
      (into (vec (take 2 o))
            (comp
             (mapcat #(str/split % #"\R"))
             (map (fn [line]
                    (if-let [ws (re-find #"^ +" line)]
                      [:<>
                       [:span.visible-whitespace {:data-content
                                                  (apply str (repeat (Math/floor (/ (count ws) 4)) "»   "))}]
                       [:span.invisible-whitespace ws]
                       (str/replace line #"^ +" "") "\n"]
                      (str line "\n")))))
            (drop 2 o))])})

(defn handle-language-filters [hiccup]
  (walk/postwalk
   (fn [o]
     (if (and (vector? o)
              (= :pre (first o))
              (vector? (second o))
              (= :code (first (second o)))
              (:class (second (second o))))
       (if-let [[_ lang] (re-find #"language-(.*)" (:class (second (second o))))]
         (if-let [f (get language-filters lang)]
           (f o)
           o)
         o)
       o))
   hiccup))

(defn inline-content [hiccup]
  (walk/postwalk
   (fn [o]
     (if-let [f (and (vector? o)
                     (= :div (first o))
                     (:inline (second o)))]
       [::hiccup/unsafe-html (slurp (io/file "site" f))]
       o))
   hiccup))

(defn hiccup->preview-string [o limit]
  (let [s (str/trim
           ((fn walk [o]
              (cond
                (string? o)
                o
                (vector? o)
                (if (#{::hiccup/unsafe-html :img :svg} (first o))
                  ""
                  (str/join " " (filter string? (map walk o))))
                (sequential? o)
                (str/join " " (filter string? (map walk o)))
                :else
                ""))
            o))]
    (subs s 0 (min (count s) limit))))

(def avatar "https://hello.arnebrasseur.net/uploads/avatar_hoc_hpf.png")
(def avatar-alt "Arne holding a microphone at Heart of Clojure 2024")
(def site-name "Arne Brasseur")

(defn layout [{:keys [title preview] :as p} & content]
  (let [preview (or preview (hiccup->preview-string content 160))
        title (str (when title (str title " — "))
                   site-name
                   (when-not title " — Technological Multi-Hyphenate"))]
    [:html
     [:head
      [:title title]
      [:meta {:charset "UTF-8"}]
      [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
      [:link {:rel "stylesheet" :href (str "/styles.css?" (System/currentTimeMillis))}]
      [:link {:rel "stylesheet" :href "assets/fonts/playfair/playfair.css"}]
      ;; [:link {:rel "stylesheet" :href "assets/fonts/sourceserif4/sourceserif4.css"}]
      [:link {:rel "stylesheet" :href "assets/fonts/atkinson/atkinson.css"}]
      [:link {:href avatar :rel "shortcut icon" :type "image/x-icon"}]
      [:meta {:name "fediverse:creator" :content "@plexus@toot.cat"}]
      ;; Open Graph / Facebook / LinkedIn / Bluesky / Mastodon
      [:meta {:property "og:type" :content "website"}]
      [:meta {:property "og:url" :content (str "https://arnebrasseur.net" (:url p))}]
      [:meta {:property "og:title" :content title}]
      [:meta {:property "og:description" :content preview}]
      [:meta {:property "og:image" :content avatar}]
      [:meta {:property "og:image:width" :content "735"}]
      [:meta {:property "og:image:height" :content "736"}]
      [:meta {:property "og:image:alt" :content avatar-alt}]
      [:meta {:property "og:site_name" :content site-name}]
      [:meta {:property "og:locale" :content "en_BE"}]
      ;; Twitter Card (also used by Bluesky and LinkedIn as a fallback)
      [:meta {:name "twitter:card" :content "summary_large_image"}]
      [:meta {:name "twitter:title" :content title}]
      [:meta {:name "twitter:description" :content preview}]
      [:meta {:name "twitter:image" :content avatar}]
      [:meta {:name "twitter:image:alt" :content avatar-alt}]]
     (into [:body] content)]))

(defn blog-post [{:keys [title date slug]} & content]
  (into 
   [:article
    [:header
     [:h1 title]
     [:div.byline (rfc-1123-date date) " by " [:a {:href "/"} "Arne Brasseur"] ". " [:a {:href (str site-origin "/" slug ".html")} "(permalink)"]]]
    content]))

(defn hiccup-heading? [e]
  (and (vector? e) (#{:h1 :h2 :h3 :h4 :h5} (first e))))

(defn heading-level [e]
  (parse-long (str (second (name (first e))))))

(defn normalise-heading-levels
  "Kramdown seems to have a weird issue where some h2 are being parsed as h4, and
  our markdown (especially old imports) can be inconsistent. Make sure the
  smallest heading level is h2, with h1 reserved for the title."
  [content]
  (let [min-heading
        (min 
         (keep (fn [e] (when (hiccup-heading? e)
                         (heading-level e)))
               content))
        delta (- (or (first min-heading) 2) 2)]
    (mapv (fn [e]
            (if (hiccup-heading? e)
              (assoc e 0 (keyword (str "h" (- (heading-level e) delta))))
              e))
          content)))

(defn read-posts []
  (->> "site/posts"
       io/file
       file-seq
       (filter #(.isFile (io/file %)))
       (keep #(slurp-md-with-preamble % "site/posts"))
       (map handle-language-filters)
       (map #(update % :content normalise-heading-levels))
       (sort-by :date)
       reverse
       (map
        (fn [p]
          (assoc p :url (str "/" (:slug p) ".html"))))))

(defn list-files-recursive [dir]
  (mapcat
   (fn [f]
     (if (.isFile (io/file f))
       [f]
       (list-files-recursive f)))
   (.listFiles (io/file dir))))

(defn read-pages []
  (->> (list-files-recursive "site")
       (remove #(.startsWith (str %) "site/posts/"))
       (filter #(.endsWith (str %) ".md"))
       (remove #(= "index.md" (.getName %)))
       (keep #(slurp-md-with-preamble % "site"))
       (map handle-language-filters)
       (map inline-content)
       reverse
       (map
        (fn [p]
          (assoc p :url (str "/" (:slug p) ".html"))))))

(defn add-parent-nav [pages]
  (for [{:keys [url] :as page} pages]
    (assoc page :parents 
           (keep (fn [u]
                   (let [u (str u ".html")]
                     (some #(when (= u (:url %))
                              (dissoc % :md :content))
                           pages)))
                 (reductions str 
                             (butlast
                              (str/split url #"(?=/)")))))))

(def left-guillemet "«")

(defn index [posts]
  [:<>
   (parse-markdown (slurp "site/index.md"))
   [:h2 "Blog Archive"]
   [:ul.post-index
    (for [{:keys [title draft slug date url]} posts
          :when (not draft)]
      [:li [:a {:href url}
            [:time (rfc-1123-date date)]
            [:span.title title]]])]])

(defn page [{:keys [title date slug parents]} & content]
  (into 
   [:article
    [:header
     (when (seq parents)
       [:nav
        (for [{:keys [title url]} parents]
          [:<> left-guillemet " " [:a {:href url} title]])])
     [:h1 title]]]
   content))

(defn socials []
  [:div.socials
   [:a {:aria-label "Arne on Mastodon" :href "https://toot.cat/@plexus" :rel "me" :title "Mastodon"}
    [:svg {:aria-hidden "true" :focusable "false" :viewBox "0 0 216.4144 232.00976" :xmlns "http://www.w3.org/2000/svg"}
     [:path {:d "M211.80734 139.0875c-3.18125 16.36625-28.4925 34.2775-57.5625 37.74875-15.15875 1.80875-30.08375 3.47125-45.99875 2.74125-26.0275-1.1925-46.565-6.2125-46.565-6.2125 0 2.53375.15625 4.94625.46875 7.2025 3.38375 25.68625 25.47 27.225 46.39125 27.9425 21.11625.7225 39.91875-5.20625 39.91875-5.20625l.8675 19.09s-14.77 7.93125-41.08125 9.39c-14.50875.7975-32.52375-.365-53.50625-5.91875C9.23234 213.82 1.40609 165.31125.20859 116.09125c-.365-14.61375-.14-28.39375-.14-39.91875 0-50.33 32.97625-65.0825 32.97625-65.0825C49.67234 3.45375 78.20359.2425 107.86484 0h.72875c29.66125.2425 58.21125 3.45375 74.8375 11.09 0 0 32.975 14.7525 32.975 65.0825 0 0 .41375 37.13375-4.59875 62.915Z M177.50984 80.077v60.94125h-24.14375v-59.15c0-12.46875-5.24625-18.7975-15.74-18.7975-11.6025 0-17.4175 7.5075-17.4175 22.3525v32.37625H96.20734V85.42325c0-14.845-5.81625-22.3525-17.41875-22.3525-10.49375 0-15.74 6.32875-15.74 18.7975v59.15H38.90484V80.077c0-12.455 3.17125-22.3525 9.54125-29.675 6.56875-7.3225 15.17125-11.07625 25.85-11.07625 12.355 0 21.71125 4.74875 27.8975 14.2475l6.01375 10.08125 6.015-10.08125c6.185-9.49875 15.54125-14.2475 27.8975-14.2475 10.6775 0 19.28 3.75375 25.85 11.07625 6.36875 7.3225 9.54 17.22 9.54 29.675Z" :fill-rule "evenodd"}]]]
   [:a {:aria-label "Arne on Bluesky" :href "https://bsky.app/profile/plexus.eurosky.social" :rel "me" :title "Bluesky"}
    [:svg {:aria-hidden "true" :focusable "false" :viewBox "0 0 568 501" :xmlns "http://www.w3.org/2000/svg"}
     [:path {:d "M123.121 33.6637C188.241 82.5526 258.281 181.681 284 234.873C309.719 181.681 379.759 82.5526 444.879 33.6637C491.866 -1.61183 568 -28.9064 568 57.9464C568 75.2916 558.055 203.659 552.222 224.501C531.947 296.954 458.067 315.434 392.347 304.249C507.222 323.8 536.444 388.56 473.333 453.32C353.473 576.312 301.061 422.461 287.631 383.039C285.169 375.812 284.017 372.431 284 375.306C283.983 372.431 282.831 375.812 280.369 383.039C266.939 422.461 214.527 576.312 94.6667 453.32C31.5556 388.56 60.7778 323.8 175.653 304.249C109.933 315.434 36.0535 296.954 15.7778 224.501C9.94525 203.659 0 75.2916 0 57.9464C0 -28.9064 76.1345 -1.61183 123.121 33.6637Z"}]]]
   [:a {:aria-label "Arne on LinkedIn" :href "https://www.linkedin.com/in/arnebrasseur/" :rel "me" :title "LinkedIn"}
    [:svg {:xmlns "http://www.w3.org/2000/svg" :viewBox "0 0 34 34" :role "img" :aria-hidden "true"}
     [:path {:fill "#0a66c2" :d "M34 2.5v29a2.5 2.5 0 0 1-2.5 2.5h-29A2.5 2.5 0 0 1 0 31.5v-29A2.5 2.5 0 0 1 2.5 0h29A2.5 2.5 0 0 1 34 2.5M10 13H5v16h5zm.45-5.5a2.88 2.88 0 0 0-2.86-2.9H7.5a2.9 2.9 0 0 0 0 5.8 2.88 2.88 0 0 0 2.95-2.81zM29 19.28c0-4.81-3.06-6.68-6.1-6.68a5.7 5.7 0 0 0-5.06 2.58h-.14V13H13v16h5v-8.51a3.32 3.32 0 0 1 3-3.58h.19c1.59 0 2.77 1 2.77 3.52V29h5z" :display "var(--svgDisplayLight)"}] [:path {:fill "#fff" :d "M34 2.5v29a2.5 2.5 0 0 1-2.5 2.5h-29A2.5 2.5 0 0 1 0 31.5v-29A2.5 2.5 0 0 1 2.5 0h29A2.5 2.5 0 0 1 34 2.5M10 13H5v16h5zm.45-5.5a2.88 2.88 0 0 0-2.86-2.9H7.5a2.9 2.9 0 0 0 0 5.8 2.88 2.88 0 0 0 2.95-2.81zM29 19.28c0-4.81-3.06-6.68-6.1-6.68a5.7 5.7 0 0 0-5.06 2.58h-.14V13H13v16h5v-8.51a3.32 3.32 0 0 1 3-3.58h.19c1.59 0 2.77 1 2.77 3.52V29h5z" :display "var(--svgDisplayDark)"}]]]])

(defn header []
  [:header
   [:section 
    [:h1 [:a {:href "/"} "Arne Brasseur"]]
    [:nav
     [:a {:href "/about.html"} "About"]
     [:a {:href "/work-with-me.html"} "Work With Me"]
     #_[:a {:href "/speaking.html"} "Speaking"]
     #_[:a {:href "/support.html"} "Support My Work"]
     [:a {:href "/contact.html"} "Contact"]
     #_[:a {:href "/newsletter.html"} "Newsletter"]
     [socials]
     ]]
   #_[:section 
      [:aside [:strong "Building a Winning Engineering Culture"]]]
   ])

(defn footer []
  [:footer
   [:section
    [:div.title
     [:img.avatar {:alt "Arne at Heart of Clojure, holding a mic" :src avatar}]
     [:h2 [:a {:href "/"} "Arne Brasseur"]]]
    [:p
     [:em 
      "Arne is a Technological Multi-Hyphenate. Software developer and technical leader, public speaker, author, conference organiser, and digital creative."
      " "
      "You can connect with him " [:a {:href "https://toot.cat/@plexus"} "on the fediverse"]
      ", on " [:a {:href "https://bsky.app/profile/plexus.eurosky.social"} "Bluesky"]
      ", or on " [:a {:href "https://www.linkedin.com/in/arnebrasseur/"} "LinkedIn"] "."]]]
   [:section
    [:h2 "About me"]
    [:nav
     [:a {:href "/about.html"} "About"]
     [:a {:href "/work-with-me.html"} "Work With Me"]
     [:a {:href "/speaking.html"} "Speaking"]
     [:a {:href "/projects.html"} "Projects"]
     [:a {:href "/support.html"} "Support My Work"]
     [:a {:href "/contact.html"} "Contact"]
     [:a {:href "/newsletter.html"} "Newsletter"]]    ]
   [:section
    [:h2 "Various"]
    [:nav
     [:a {:href "/coderdojo_pingpong.html"} "CoderDojo Pingpong Project (Dutch)"]
     [:a {:href "/coderdojo_breakout.html"} "CoderDojo Breakout Project (Dutch)"]
     [:a {:href "/coderdojo_html_css.html"} "CoderDojo HTML en CSS"]
     [:a {:href "/calendar.html"} "My Calendar System"]]]
   [:section
    [:h2 "Credits"]
    [:p "The typeface used on this site is " [:a {:href "https://www.brailleinstitute.org/freefont/"} "Atkinson Hyperlegible"] " by the Braille Institute of America."]]
   [:section
    [socials]]])

(defn paths []
  (let [posts (read-posts)
        pages (add-parent-nav (read-pages))]
    (-> {"/index.html" [layout {}
                        [header]
                        [:main [index posts]]
                        [footer]]
         "/styles.css" {:status 200
                        :headers {"content-type" "text/css"}
                        :body (o/defined-styles {:compress? false})}}
        (into (map (fn [{:keys [slug url] :as post}]
                     [url
                      [layout post
                       [header]
                       [:main [blog-post post (:content post)]]
                       [footer]]]))
              posts)
        (into (map (fn [{:keys [slug url] :as p}]
                     [url
                      [layout p
                       [header]
                       [:main [page p (:content p)]]
                       [footer]]]))
              pages))))

(defn response [o]
  (cond
    (map? o) o
    (string? o) {:status 200, :body o}
    (vector? o) {:status 200, :headers {"content-type" "text/html"} :body (hiccup/render o)}))

(defn render []
  (io/make-parents "out/index.html")
  (doseq [[path res] (paths)
          :let [out (str "out" path)]]
    (io/make-parents out)
    (spit out (:body (response res)))))

(defn handler [opts]
  (let [dirs (map #(#'bb-server/file-router % nil)
                  ["./public"])]
    (fn [{:keys [uri request-method] :as req}]
      (println " " (str/upper-case (name request-method)) uri)
      (let [paths (paths)
            uri (if (= "/" uri) "/index.html" uri)]
        (if-let [res (get paths uri)]
          (response res)
          (let [req (update req :headers dissoc "range")]
            (some (fn [d]
                    (let [res (d req)]
                      (when (not= 404 (:status res))
                        #_(let [uri (if (= "/" uri) "/index.html" uri)
                                target  (io/file "out" (subs uri 1))]
                            (.mkdirs (io/file (.getParent target)))
                            (spit target (slurp (:body res))))
                        res)))
                  dirs)))))))

(defn run-server [opts]
  (let [port (:port opts 3800)]
    (println "Starting server on port" port)
    (server/run-server (fn [req] ((handler opts) req)) {:port port})))

(render)

(comment
  (run-server {})

  )
