(ns user)

(defmacro jit
  [sym]
  `(requiring-resolve '~sym))

(defn go []
  ((jit net.arnebrasseur/run-server) {}))

(defn browse []
  ((jit clojure.java.browse/browse-url) "http://localhost:3800"))
