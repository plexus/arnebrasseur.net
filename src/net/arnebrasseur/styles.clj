(ns net.arnebrasseur.styles
  {:ornament/prefix ""}
  (:require
   [clojure.string :as str]
   [lambdaisland.ornament :as o]))

(o/defprop --blue-black  "#010322")
(o/defprop --mirage      "#0c182e")
(o/defprop --arapawa     "#01095e")
(o/defprop --navy        "#020e9a")
(o/defprop --nightshade  "#787887")
(o/defprop --lavender    "#E6E8FF")
(o/defprop --sunshine    "#f7ff62")
(o/defprop --laser-lemon "#f3f976")
(o/defprop --sandstorm   "#f5f7c8")
(o/defprop --butter      "#ffffe8")

(o/defprop --primary --blue-black)
(o/defprop --secondary --sandstorm)

(o/defprop --foreground-color --blue-black)
(o/defprop --background-color --butter)

(o/defprop --svg-color --foreground-color)
(o/defprop --link-color --navy)
(o/defprop --link-active-color --arapawa)
(o/defprop --highlight-color --sunshine)

(o/defprop --body-font "'Atkinson Hyperlegible Next',sans-serif" #_"'Source Serif 4', serif")
(o/defprop --mono-font "'Atkinson Hyperlegible Mono',monospace")

(o/defprop --heading-font --body-font #_"'Playfair', sans-serif")

(o/defprop --base-line-height 1.5)
(o/defprop --heading-line-height 1.15)
(o/defprop --main-container-width "48em")

(defn utopia-clamp
  "Fluid clamp() CSS value using the Utopia formula."
  [min-base max-base ratio i min-width max-width]
  (let [min-size    (* min-base (Math/pow ratio i))
        max-size    (* max-base (Math/pow ratio i))
        slope       (/ (- max-size min-size)
                       (- max-width min-width))
        y-intercept (- min-size (* min-width slope))]
    (format "clamp(%.2frem, %.6frem + %.6fvw, %.2frem)"
            (double min-size) (double y-intercept) (double (* 100 slope)) (double max-size))))

(defmacro fluid-props []
  (let [min-vw 20
        max-vw 90
        min-base 1
        max-base 1.25
        ratio 1.25
        space-min 0.5
        space-max 0.75
        space-ratio 1.5]
    `(do
       ~@(for [i (range -3 7)]
           `(o/defprop ~(symbol (str "--text-fluid-" (if (neg-int? i)
                                                       (apply str "0" (repeat (- i) "0"))
                                                       i)))
              ~(utopia-clamp min-base max-base ratio i min-vw max-vw)))
       ~@(for [i (range -3 15)]
           `(o/defprop ~(symbol (str "--space-" (if (neg-int? i)
                                                  (apply str "0" (repeat (- i) "0"))
                                                  i)))
              ~(utopia-clamp space-min space-max space-ratio i min-vw max-vw))))))

(fluid-props)

(o/defrules reset
  [#{:* "*::before" "*::after"}
   {:box-sizing "border-box"
    :margin 0
    :padding 0}]
  [:body {:overflow-wrap "break-word"}])

(o/defrules layout
  [:body :flex :flex-col
   {:min-height "100vh"}]
  [:main {:flex 1}])

(o/defrules text
  [:html {:font-size "100%"
          :line-height --base-line-height}]
  [#{:h1 :h2 :h3 :h4 :h5} {:line-height --heading-line-height}]
  [:h1   {:font-size --text-fluid-6}]
  [:h2   {:font-size --text-fluid-5}]
  [:h3   {:font-size --text-fluid-4}]
  [:h4   {:font-size --text-fluid-3}]
  [:h5   {:font-size --text-fluid-2}]
  [:body {:font-size --text-fluid-1}]
  )

(o/defrules spacing
  [:main {:width "100%"
          :max-width --main-container-width
          :margin    "0 auto"
          :padding-left --space-0
          :padding-right --space-0}]
  [:footer
   [:>* {:max-width --main-container-width
         :margin    "0 auto"
         :padding-left --space-0
         :padding-right --space-0}]
   [:>:first-child {:padding-top --space-1}]
   [:>:last-child {:padding-bottom --space-2}]]
  [:h1 {:margin-top --space-4 :margin-bottom --space-2}]
  [:h2 {:margin-top --space-3 :margin-bottom --space-1}]
  [:h3 {:margin-top --space-2 :margin-bottom --space-0}]
  [:h4 {:margin-top --space-1 :margin-bottom --space-00}]
  [:p {:margin-bottom --space-1}]
  [:pre {:margin-bottom --space-1
         :padding --space-0}]
  [:blockquote
   {:display "flex"
    :flex-direction "column"
    :gap --space-00
    :padding --space-0
    :margin-bottom --space-1}
   [">:first-child" {:margin-top 0}]
   [">:last-child" {:margin-bottom 0}]]
  [#{:ul :ol}
   {:margin-bottom --space-1
    :padding-left --space-2}])

(o/defrules blog
  [:.byline
   {:font-size --text-fluid-0
    :padding-bottom --space-2
    :margin-bottom --space-3
    :border-bottom (str "2px solid " --nightshade #_--foreground-color)}])

(o/defrules typograhpy
  [:body
   {:font-family --body-font
    #_#_:font-weight 300}]
  [#{:h1 :h2 :h3 :h4 :h5}
   {:font-family --heading-font
    :font-weight "400"
    :letter-spacing "-0.03em"}]
  [#{:pre :code}
   {:font-family --mono-font}]
  ["main::after" {:display "block"
                  :text-align "center"
                  :font-size --text-fluid-3
                  :content (pr-str "❦")
                  :margin-top --space-2
                  :margin-bottom --space-2}])

(o/defrules colour
  [:body
   {:color            --foreground-color
    :background-color --background-color}]
  [:a {:color --link-color}]
  [#{:a:focus :a:active} {:color --link-active-color
                          :background-color --highlight-color}]
  [:footer
   {:color            --background-color
    :background-color --foreground-color
    --svg-color --background-color
    --link-color --sunshine
    --link-active-color --navy
    --highlight-color --butter}]
  [:code {:background-color --lavender}]
  [:pre {:background-color --lavender}
   [:code {:background-color --lavender}]]
  [:blockquote
   {:border-left      (str "3px solid " --foreground-color)
    :background-color --butter}])

(o/defrules styles
  [:a {:text-decoration "underline dotted"}]
  [:a:hover {:text-decoration "underline solid"}]
  [:pre
   {:border-radius    "0.1rem"
    :box-shadow       "rgba(0, 0, 0, 0.16) 0px 1px 4px"
    :overflow         "auto"}]

  [:blockquote
   {:border-radius    "0.2rem"
    :box-shadow       "rgba(0, 0, 0, 0.16) 0px 1px 4px"}]

  [:img {:max-width "100%"}]

  [:.invisible-whitespace
   {:display "inline-block"
    :width   0}]

  [:.visible-whitespace
   {:opacity "0.2"
    ;;:user-select "none"
    }]

  [".visible-whitespace::before"
   {:content "attr(data-content)"}]

  [:.socials {:display "flex" :gap --space-0 :line-height 2}
   [:svg {:width "1em" :height "1em"}
    [:path {:fill --svg-color}]]]
  
  [:body>header
   {:background-color --sunshine
    :border-bottom (str "2px solid "
                        --foreground-color)}
   [:section
    {:max-width --main-container-width
     :width "100%"
     :margin "0 auto"
     :padding --space-0
     :display "flex"
     :font-variant-caps "small-caps"
     :justify-content "space-between"}]
   
   [:h1 {:font-size "1em"
         :margin 0
         :line-height --base-line-height}
    [:a {:text-decoration "none"}]]
   [:nav
    {:display "flex"
     :flex-direction "column"
     :align-items "flex-end"
     :gap --space-0}]
   
   [:a {:color --foreground-color
        :text-decoration "underline"}]]

  [:article>header
   {:margin-top --space-4
    :margin-bottom --space-2}
   [:h1 {:margin 0}]]

  [:.post-index
   {:display "flex"
    :flex-direction "column"
    :gap --space-1
    :list-style "none"
    :margin 0
    :padding 0}
   [:a {:display "flex"
        :flex-direction "column"
        :text-decoration "none"
        :color --foreground-color}
    [:time {:font-size "80%"}]
    [:.title {:text-decoration "underline"}]]]
  
  [:footer
   {:border-top (str "4px solid " --highlight-color)
    :padding-top --space-2}
   [:h2 {:margin 0}
    [:a {:text-decoration "none"}]]
   [:.title {:display "flex"
             :flex-direction "row"
             :align-items "center"
             :gap --space-1
             :margin-bottom --space-1}]
   [:.avatar {:flex 0
              :border-radius "5%"
              :border (str "2px solid " --secondary)
              :width --space-6}]
   [:section {:margin-bottom --space-1}]
   [:nav
    {:display "flex"
     :flex-direction "column"}]
   ])
