(ns repro.main
  (:require [clojure.core.async :refer [go <!]]
            [datahike.api :as d]
            [konserve.indexeddb]))

(def db-cfg
  {:store {:backend         :tiered
           :id              #uuid "80a60a3e-a2bb-4c7a-aeaf-55eb99e9e34f"
           :opts            {:sync? false}
           :frontend-config {:backend :memory
                             :id      #uuid "80a60a3e-a2bb-4c7a-aeaf-55eb99e9e34f"
                             :opts    {:sync? false}}
           :backend-config  {:backend :indexeddb
                             :name    "80a60a3e-a2bb-4c7a-aeaf-55eb99e9e34f"
                             :id      #uuid "80a60a3e-a2bb-4c7a-aeaf-55eb99e9e34f"
                             :opts    {:sync? false}}}
   :schema-flexibility :write
   :keep-history? false})

(defn main []
  (go
    (when-not (<! (d/database-exists? db-cfg {:sync? false}))
      (<! (d/create-database db-cfg))
      (let [conn (<! (d/connect db-cfg {:sync? false}))]
        (<! (d/transact! conn [{:db/ident :foo :db/valueType :db.type/string
                                :db/cardinality :db.cardinality/one}
                               {:foo "bar"}]))))
    (let [conn (<! (d/connect db-cfg {:sync? false}))
          _ (println "connected")
          ;; We get here, then get an assert error in the js console.
          result (d/q '[:find ?v . :where [?e :foo ?v]] @conn)]
      (js/console.log "result:" result))))


;; Uncaught Error: Assert failed: -blob-exists? requires async, got env: {:sync? true}
;; (not (:sync? env))
;;     konserve$impl$storage_layout$PBackingStore$_blob_exists_QMARK_$arity$3 http://localhost:8090/js/cljs-runtime/konserve.indexeddb.js:2260
;;     konserve$impl$storage_layout$_blob_exists_QMARK_ http://localhost:8090/js/cljs-runtime/konserve.impl.storage_layout.js:150
;;     konserve$protocols$PEDNKeyValueStore$_exists_QMARK_$arity$3 http://localhost:8090/js/cljs-runtime/konserve.impl.defaults.js:7287
;;     konserve$protocols$PEDNKeyValueStore$_get_in$arity$4 http://localhost:8090/js/cljs-runtime/konserve.impl.defaults.js:7601
;;     konserve$protocols$_get_in http://localhost:8090/js/cljs-runtime/konserve.protocols.js:78
;;     konserve$protocols$PEDNKeyValueStore$_get_in$arity$4 http://localhost:8090/js/cljs-runtime/konserve.tiered.js:6414
;;     konserve$protocols$_get_in http://localhost:8090/js/cljs-runtime/konserve.protocols.js:78
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/konserve.core.js:711
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/konserve.core.js:1263
;;     me$tonsky$persistent_sorted_set$impl$storage$IStorage$restore$arity$3 http://localhost:8090/js/cljs-runtime/datahike.index.persistent_set.js:999
;;     me$tonsky$persistent_sorted_set$impl$storage$restore http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.impl.storage.js:46
;;     me$tonsky$persistent_sorted_set$btset$$$root http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.btset.js:30
;;     me$tonsky$persistent_sorted_set$btset$$$seek http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.btset.js:4011
;;     cljs$core$IFn$_invoke$arity$5 http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.btset.js:6408
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.btset.js:6396
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.js:547
;;     datahike$index$interface$IIndex$_slice$arity$4 http://localhost:8090/js/cljs-runtime/datahike.index.persistent_set.js:683
;;     datahike$index$interface$_slice http://localhost:8090/js/cljs-runtime/datahike.index.interface.js:227
;;     get_search_strategy_impl http://localhost:8090/js/cljs-runtime/datahike.db.search.js:576
;;     datoms http://localhost:8090/js/cljs-runtime/datahike.query.js:10782
;;     G__131029__7 http://localhost:8090/js/cljs-runtime/datahike.query.js:10790
;;     G__131041__2 http://localhost:8090/js/cljs-runtime/datahike.query.js:10915
;;     3 http://localhost:8090/js/cljs-runtime/cljs.core.js:20734
;;     2 http://localhost:8090/js/cljs-runtime/cljs.core.js:20735
;;     cljs$core$IReduce$_reduce$arity$3 http://localhost:8090/js/cljs-runtime/cljs.core.js:20750
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/cljs.core.js:8451
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/cljs.core.js:8593
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/cljs.core.js:19545
;;     search_batch_fn http://localhost:8090/js/cljs-runtime/datahike.query.js:10946
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/datahike.db.search.js:772
;;     contextual_batch_search http://localhost:8090/js/cljs-runtime/datahike.db.js:379
;;     datahike$db$contextual_batch_search http://localhost:8090/js/cljs-runtime/datahike.db.js:380
;;     datahike$db$interface$ISearch$_batch_search$arity$4 http://localhost:8090/js/cljs-runtime/datahike.db.js:867
;;     datahike$db$interface$_batch_search http://localhost:8090/js/cljs-runtime/datahike.db.interface.js:376
;;     datahike$db$interface$batch_search http://localhost:8090/js/cljs-runtime/datahike.db.interface.js:386
;;     new_rel http://localhost:8090/js/cljs-runtime/datahike.query.js:10955
;;     datahike$query$lookup_batch_search http://localhost:8090/js/cljs-runtime/datahike.query.js:10958
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/datahike.query.js:11191
;;     3 http://localhost:8090/js/cljs-runtime/datahike.query.js:11233
;;     datahike$query_stats$update_ctx_with_stats http://localhost:8090/js/cljs-runtime/datahike.query_stats.js:28
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/datahike.query.js:11232
;;     cljs$core$IFn$_invoke$arity$2 http://localhost:8090/js/cljs-runtime/datahike.query.js:11228
;;     datahike$query$resolve_clause http://localhost:8090/js/cljs-runtime/datahike.query.js:11256
;;     datahike$tools$reduce_clauses http://localhost:8090/js/cljs-runtime/datahike.tools.js:188
;;     datahike$tools$resolve_clauses http://localhost:8090/js/cljs-runtime/datahike.tools.js:216
;;     datahike$query$_q http://localhost:8090/js/cljs-runtime/datahike.query.js:11264
;;     datahike$query$raw_q http://localhost:8090/js/cljs-runtime/datahike.query.js:11820
;;     cljs$core$IFn$_invoke$arity$variadic http://localhost:8090/js/cljs-runtime/datahike.query.js:814
;;     datahike$query$q http://localhost:8090/js/cljs-runtime/datahike.query.js:809
;;     switch__28046__auto__ http://localhost:8090/js/cljs-runtime/repro.main.js:79
;;     ret_value__28048__auto__ http://localhost:8090/js/cljs-runtime/repro.main.js:136
;;     repro$main$main_$_state_machine__28047__auto____1 http://localhost:8090/js/cljs-runtime/repro.main.js:158
;;     cljs$core$async$impl$ioc_helpers$run_state_machine http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.ioc_helpers.js:91
;;     cljs$core$async$impl$ioc_helpers$run_state_machine_wrapped http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.ioc_helpers.js:94
;;     temp__5823__auto__ http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.ioc_helpers.js:113
;;     G__23346 http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.channels.js:201
;;     cljs$core$async$impl$dispatch$process_messages http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.dispatch.js:16
;;     NextJS 3
;;     cljs$core$async$impl$dispatch$queue_dispatcher http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.dispatch.js:42
;;     cljs$core$async$impl$dispatch$run http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.dispatch.js:48
;;     repro$main$main http://localhost:8090/js/cljs-runtime/repro.main.js:5
;;     <anonymous> http://localhost:8090/js/cljs-runtime/shadow.module.main.append.js:4
;;     globalEval http://localhost:8090/app-js/main.js:434
;;     evalLoad http://localhost:8090/app-js/main.js:1405
;;     <anonymous> http://localhost:8090/app-js/main.js:1712
;; main.js line 434 > eval:2260:8
;;     konserve$impl$storage_layout$PBackingStore$_blob_exists_QMARK_$arity$3 http://localhost:8090/js/cljs-runtime/konserve.indexeddb.js:2260
;;     konserve$impl$storage_layout$_blob_exists_QMARK_ http://localhost:8090/js/cljs-runtime/konserve.impl.storage_layout.js:150
;;     konserve$protocols$PEDNKeyValueStore$_exists_QMARK_$arity$3 http://localhost:8090/js/cljs-runtime/konserve.impl.defaults.js:7287
;;     konserve$protocols$PEDNKeyValueStore$_get_in$arity$4 http://localhost:8090/js/cljs-runtime/konserve.impl.defaults.js:7601
;;     konserve$protocols$_get_in http://localhost:8090/js/cljs-runtime/konserve.protocols.js:78
;;     konserve$protocols$PEDNKeyValueStore$_get_in$arity$4 http://localhost:8090/js/cljs-runtime/konserve.tiered.js:6414
;;     konserve$protocols$_get_in http://localhost:8090/js/cljs-runtime/konserve.protocols.js:78
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/konserve.core.js:711
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/konserve.core.js:1263
;;     me$tonsky$persistent_sorted_set$impl$storage$IStorage$restore$arity$3 http://localhost:8090/js/cljs-runtime/datahike.index.persistent_set.js:999
;;     me$tonsky$persistent_sorted_set$impl$storage$restore http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.impl.storage.js:46
;;     me$tonsky$persistent_sorted_set$btset$$$root http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.btset.js:30
;;     me$tonsky$persistent_sorted_set$btset$$$seek http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.btset.js:4011
;;     cljs$core$IFn$_invoke$arity$5 http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.btset.js:6408
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.btset.js:6396
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/me.tonsky.persistent_sorted_set.js:547
;;     datahike$index$interface$IIndex$_slice$arity$4 http://localhost:8090/js/cljs-runtime/datahike.index.persistent_set.js:683
;;     datahike$index$interface$_slice http://localhost:8090/js/cljs-runtime/datahike.index.interface.js:227
;;     get_search_strategy_impl http://localhost:8090/js/cljs-runtime/datahike.db.search.js:576
;;     datoms http://localhost:8090/js/cljs-runtime/datahike.query.js:10782
;;     G__131029__7 http://localhost:8090/js/cljs-runtime/datahike.query.js:10790
;;     G__131041__2 http://localhost:8090/js/cljs-runtime/datahike.query.js:10915
;;     3 http://localhost:8090/js/cljs-runtime/cljs.core.js:20734
;;     2 http://localhost:8090/js/cljs-runtime/cljs.core.js:20735
;;     cljs$core$IReduce$_reduce$arity$3 http://localhost:8090/js/cljs-runtime/cljs.core.js:20750
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/cljs.core.js:8451
;;     cljs$core$IFn$_invoke$arity$4 http://localhost:8090/js/cljs-runtime/cljs.core.js:8593
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/cljs.core.js:19545
;;     search_batch_fn http://localhost:8090/js/cljs-runtime/datahike.query.js:10946
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/datahike.db.search.js:772
;;     contextual_batch_search http://localhost:8090/js/cljs-runtime/datahike.db.js:379
;;     datahike$db$contextual_batch_search http://localhost:8090/js/cljs-runtime/datahike.db.js:380
;;     datahike$db$interface$ISearch$_batch_search$arity$4 http://localhost:8090/js/cljs-runtime/datahike.db.js:867
;;     datahike$db$interface$_batch_search http://localhost:8090/js/cljs-runtime/datahike.db.interface.js:376
;;     datahike$db$interface$batch_search http://localhost:8090/js/cljs-runtime/datahike.db.interface.js:386
;;     new_rel http://localhost:8090/js/cljs-runtime/datahike.query.js:10955
;;     datahike$query$lookup_batch_search http://localhost:8090/js/cljs-runtime/datahike.query.js:10958
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/datahike.query.js:11191
;;     3 http://localhost:8090/js/cljs-runtime/datahike.query.js:11233
;;     datahike$query_stats$update_ctx_with_stats http://localhost:8090/js/cljs-runtime/datahike.query_stats.js:28
;;     cljs$core$IFn$_invoke$arity$3 http://localhost:8090/js/cljs-runtime/datahike.query.js:11232
;;     cljs$core$IFn$_invoke$arity$2 http://localhost:8090/js/cljs-runtime/datahike.query.js:11228
;;     datahike$query$resolve_clause http://localhost:8090/js/cljs-runtime/datahike.query.js:11256
;;     datahike$tools$reduce_clauses http://localhost:8090/js/cljs-runtime/datahike.tools.js:188
;;     datahike$tools$resolve_clauses http://localhost:8090/js/cljs-runtime/datahike.tools.js:216
;;     datahike$query$_q http://localhost:8090/js/cljs-runtime/datahike.query.js:11264
;;     datahike$query$raw_q http://localhost:8090/js/cljs-runtime/datahike.query.js:11820
;;     cljs$core$IFn$_invoke$arity$variadic http://localhost:8090/js/cljs-runtime/datahike.query.js:814
;;     datahike$query$q http://localhost:8090/js/cljs-runtime/datahike.query.js:809
;;     switch__28046__auto__ http://localhost:8090/js/cljs-runtime/repro.main.js:79
;;     ret_value__28048__auto__ http://localhost:8090/js/cljs-runtime/repro.main.js:136
;;     repro$main$main_$_state_machine__28047__auto____1 http://localhost:8090/js/cljs-runtime/repro.main.js:158
;;     cljs$core$async$impl$ioc_helpers$run_state_machine http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.ioc_helpers.js:91
;;     cljs$core$async$impl$ioc_helpers$run_state_machine_wrapped http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.ioc_helpers.js:94
;;     temp__5823__auto__ http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.ioc_helpers.js:113
;;     G__23346 http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.channels.js:201
;;     cljs$core$async$impl$dispatch$process_messages http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.dispatch.js:16
;;     NextJS 3
;;     cljs$core$async$impl$dispatch$queue_dispatcher http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.dispatch.js:42
;;     cljs$core$async$impl$dispatch$run http://localhost:8090/js/cljs-runtime/cljs.core.async.impl.dispatch.js:48
;;     repro$main$main http://localhost:8090/js/cljs-runtime/repro.main.js:5
;;     <anonymous> http://localhost:8090/js/cljs-runtime/shadow.module.main.append.js:4
;;     globalEval http://localhost:8090/app-js/main.js:434
;;     evalLoad http://localhost:8090/app-js/main.js:1405
;;     <anonymous> http://localhost:8090/app-js/main.js:1712
